package model;

public abstract class LibraryItem {
    private String itemId;
    private String title;
    private String authorOrPublisher;
    private String shelfLocation;

    public LibraryItem(String itemId, String title, String authorOrPublisher, String shelfLocation) {
        this.itemId = itemId;
        this.title = title;
        this.authorOrPublisher = authorOrPublisher;
        this.shelfLocation = shelfLocation;
    }

    public String getItemId() { return itemId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthorOrPublisher() { return authorOrPublisher; }
    public void setAuthorOrPublisher(String authorOrPublisher) { this.authorOrPublisher = authorOrPublisher; }
    public String getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }

    public abstract String getCategory();
    public abstract String getSpecOrStockInfo();
    public abstract String getStatus();
    public abstract String toCSV();
}