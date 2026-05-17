package com.example.mlkitapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.List;

public class ImageListAdapter extends ArrayAdapter<ImageItem> {

    private final Context context;
    private final List<ImageItem> itemList;

    public ImageListAdapter(Context context, List<ImageItem> itemList) {
        // Pass 0 as the resource id because we inflate the layout manually in getView
        super(context, 0, itemList);
        this.context  = context;
        this.itemList = itemList;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        // ListView reuses views as the user scrolls (view recycling).
        // Only inflate a new view when convertView is null (first time this row appears).
        // Reusing convertView avoids expensive inflation on every scroll event.
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                .inflate(R.layout.list_item, parent, false);
        }

        ImageItem item      = getItem(position);
        ImageView imgListItem = convertView.findViewById(R.id.imgListItem);
        TextView  tvListItem  = convertView.findViewById(R.id.tvListItem);

        // Show the reader name as the list row label
        tvListItem.setText(item != null ? item.getReader() : "");

        // Reconstruct the full image path from the filename stored in Firebase.
        // getFilesDir() returns the app's private internal storage directory.
        if (item != null && item.getFilename() != null) {
            String imgPath = context.getFilesDir().getAbsolutePath()
                + "/" + item.getFilename() + ".jpg";
            Bitmap bmp = BitmapFactory.decodeFile(imgPath);
            if (bmp != null) {
                imgListItem.setImageBitmap(bmp);
            } else {
                // Fallback system icon when the image file is missing from device storage
                imgListItem.setImageResource(android.R.drawable.ic_menu_gallery);
                Log.w("Adapter", "Image not found: " + imgPath);
            }
        }

        // Alternate row background — even rows white, odd rows light grey
        convertView.setBackgroundColor(
            position % 2 == 0 ? Color.WHITE : Color.parseColor("#E0E0E0")
        );

        return convertView;
    }
}