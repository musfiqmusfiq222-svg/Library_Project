package model;

public class AcademicBook extends LibraryItem {
    private String isbn;
    private String borrowerInfo;

    public AcademicBook(String itemId, String title, String author, String shelfLocation, String isbn, String borrowerInfo) {
        super(itemId, title, author, shelfLocation);
        this.isbn = isbn;
        this.borrowerInfo = borrowerInfo == null ? "" : borrowerInfo.trim();
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getBorrowerInfo() { return borrowerInfo; }
    public void setBorrowerInfo(String borrowerInfo) { this.borrowerInfo = borrowerInfo.trim(); }

    public boolean isBorrowed() {
        return !borrowerInfo.isEmpty();
    }

    @Override
    public String getCategory() {
        return "Academic Book";
    }

    @Override
    public String getSpecOrStockInfo() {
        return "ISBN: " + isbn;
    }

    @Override
    public String getStatus() {
        return isBorrowed() ? "Borrowed (" + borrowerInfo + ")" : "Available";
    }

    @Override
    public String toCSV() {
        return String.join(",", "Academic Book", getItemId(), getTitle(), getAuthorOrPublisher(), getShelfLocation(), isbn, borrowerInfo);
    }
}