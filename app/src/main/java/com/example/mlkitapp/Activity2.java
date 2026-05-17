package com.example.mlkitapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class Activity2 extends AppCompatActivity {

    // Permission request codes
    private static final int PERMISSION_CAMERA  = 101;
    private static final int PERMISSION_STORAGE = 102;

    private String readerMode;
    private String mlResult;
    private String imagePath;
    private Bitmap currentBitmap;

    private TextView tvTitle, tvSubtitle;
    private ImageView imgDisplay;
    private Button btnOpenCamera, btnLoadImage, btnEditResult;

    // Modern replacement for startActivityForResult
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        currentBitmap = (Bitmap) extras.get("data");
                        processCapturedImage();
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        try {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), uri);
                                currentBitmap = ImageDecoder.decodeBitmap(source, (decoder, info, src) -> {
                                    decoder.setMutableRequired(true);
                                });
                            } else {
                                currentBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                            }
                            processCapturedImage();
                        } catch (IOException e) {
                            Log.e("Activity2", "Failed to load gallery image", e);
                            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_2);

        readerMode   = getIntent().getStringExtra("MODE");
        int imageRes = getIntent().getIntExtra("IMAGE_RES", -1);

        tvTitle       = findViewById(R.id.tvTitle);
        tvSubtitle    = findViewById(R.id.tvSubtitle);
        imgDisplay    = findViewById(R.id.imgDisplay);
        btnOpenCamera = findViewById(R.id.btnOpenCamera);
        btnLoadImage  = findViewById(R.id.btnLoadImage);
        btnEditResult = findViewById(R.id.btnEditResult);

        if (imageRes != -1) {
            imgDisplay.setImageResource(imageRes);
        }

        switch (readerMode != null ? readerMode : "") {
            case "barcode": tvTitle.setText("Barcode Reader"); break;
            case "content": tvTitle.setText("Content Reader"); break;
            case "text":    tvTitle.setText("Text Reader");    break;
        }

        btnOpenCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, PERMISSION_CAMERA);
            }
        });

        btnLoadImage.setOnClickListener(v -> {
            String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

            if (ContextCompat.checkSelfPermission(this, permission)
                    == PackageManager.PERMISSION_GRANTED) {
                launchGallery();
            } else {
                ActivityCompat.requestPermissions(this,
                    new String[]{permission}, PERMISSION_STORAGE);
            }
        });

        btnEditResult.setOnClickListener(v -> {
            Intent intent = new Intent(this, Activity5.class);
            intent.putExtra("MODE",       readerMode);
            intent.putExtra("ML_RESULT",  mlResult);
            intent.putExtra("IMAGE_PATH", imagePath);
            intent.putExtra("IS_NEW",     true);
            startActivity(intent);
        });
    }

    private void launchCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }

    private void launchGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void processCapturedImage() {
        if (currentBitmap != null) {
            imgDisplay.setImageBitmap(currentBitmap);
            imagePath = saveImageToInternalStorage(currentBitmap);
            runMLKit(currentBitmap);
        }
    }

    private String saveImageToInternalStorage(Bitmap bitmap) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        File file = new File(getFilesDir(), timestamp + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.flush();
        } catch (IOException e) {
            Log.e("Activity2", "Failed to save image", e);
            return null;
        }
        return file.getAbsolutePath();
    }

    private void runMLKit(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        switch (readerMode != null ? readerMode : "") {
            case "barcode": runBarcodeScanner(image); break;
            case "content": runContentReader(image);  break;
            case "text":    runTextReader(image);      break;
        }
    }

    private void runBarcodeScanner(InputImage image) {
        BarcodeScanner scanner = BarcodeScanning.getClient();
        scanner.process(image)
            .addOnSuccessListener(barcodes -> {
                if (barcodes.isEmpty()) {
                    mlResult = "No barcode detected";
                } else {
                    StringBuilder sb = new StringBuilder("Detected barcode: ");
                    for (Barcode b : barcodes) {
                        sb.append(b.getRawValue()).append(" ");
                    }
                    mlResult = sb.toString().trim();
                }
                tvSubtitle.setText(mlResult);
                btnEditResult.setVisibility(View.VISIBLE);
            })
            .addOnFailureListener(e -> {
                tvSubtitle.setText("Barcode detection failed: " + e.getMessage());
                Log.e("MLKit", "Barcode error", e);
            });
    }

    private void runContentReader(InputImage image) {
        ImageLabeler labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);
        labeler.process(image)
            .addOnSuccessListener(labels -> {
                if (labels.isEmpty()) {
                    mlResult = "No content recognised";
                } else {
                    StringBuilder sb = new StringBuilder("Recognised image content:\n");
                    int i = 1;
                    for (ImageLabel label : labels) {
                        sb.append(i).append(". ")
                          .append(label.getText())
                          .append(": (")
                          .append(String.format("%.2f", label.getConfidence() * 100))
                          .append("% confidence)\n");
                        i++;
                    }
                    mlResult = sb.toString().trim();
                }
                tvSubtitle.setText(mlResult);
                btnEditResult.setVisibility(View.VISIBLE);
            })
            .addOnFailureListener(e -> {
                tvSubtitle.setText("Content recognition failed: " + e.getMessage());
                Log.e("MLKit", "Content error", e);
            });
    }

    private void runTextReader(InputImage image) {
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        recognizer.process(image)
            .addOnSuccessListener(visionText -> {
                String extracted = visionText.getText().trim();
                mlResult = extracted.isEmpty()
                    ? "No text detected"
                    : "Extracted text: " + extracted;
                tvSubtitle.setText(mlResult);
                btnEditResult.setVisibility(View.VISIBLE);
            })
            .addOnFailureListener(e -> {
                tvSubtitle.setText("Text recognition failed: " + e.getMessage());
                Log.e("MLKit", "Text error", e);
            });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean granted = grantResults.length > 0
            && grantResults[0] == PackageManager.PERMISSION_GRANTED;

        if (requestCode == PERMISSION_CAMERA) {
            if (granted) launchCamera();
            else Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();

        } else if (requestCode == PERMISSION_STORAGE) {
            if (granted) launchGallery();
            else Toast.makeText(this, "Storage permission required", Toast.LENGTH_SHORT).show();
        }
    }
}