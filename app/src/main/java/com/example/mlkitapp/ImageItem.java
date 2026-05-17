package com.example.mlkitapp;

public class ImageItem {

    // Firebase push key — identifies this record for update/delete operations.
    // NOT stored as a field inside Firebase; populated in memory after reading a snapshot.
    private String key;

    // Timestamp string used as both the image filename on device (filename.jpg in getFilesDir())
    // and as the Firebase child key so the two stay permanently linked.
    private String filename;

    // Reader type label shown in the list and editable by the user in Activity5.
    // Examples: "Barcode Reader", "Content Reader", "Text Reader"
    private String reader;

    // Full ML Kit result string — editable by the user in Activity5 before saving.
    private String text;

    // Firebase requires a no-argument constructor to deserialize snapshots.
    // Without this, getValue(ImageItem.class) throws a RuntimeException.
    public ImageItem() { }

    // Full constructor used when manually building items from Firebase snapshots
    // inside Activity6's ValueEventListener (child key + three field values).
    public ImageItem(String key, String filename, String reader, String text) {
        this.key      = key;
        this.filename = filename;
        this.reader   = reader;
        this.text     = text;
    }

    // Firebase push key — set after reading a snapshot, never written to Firebase itself.
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    // Timestamp filename — links the Firebase record to the .jpg file in internal storage.
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    // Reader type label — displayed in the ListView row and pre-filled in Activity5's etReader.
    public String getReader() { return reader; }
    public void setReader(String reader) { this.reader = reader; }

    // ML Kit result text — pre-filled in Activity5's etResult for the user to review and edit.
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}