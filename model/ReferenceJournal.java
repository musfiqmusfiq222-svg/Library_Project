package model;

public class ReferenceJournal extends LibraryItem {
    private int availableCopies;
    private int minAlertLimit;

    public ReferenceJournal(String itemId, String title, String publisher, String shelfLocation, int availableCopies, int minAlertLimit) {
        super(itemId, title, publisher, shelfLocation);
        this.availableCopies = availableCopies;
        this.minAlertLimit = minAlertLimit;
    }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
    public int getMinAlertLimit() { return minAlertLimit; }
    public void setMinAlertLimit(int minAlertLimit) { this.minAlertLimit = minAlertLimit; }

    public boolean isLowStock() {
        return availableCopies <= minAlertLimit;
    }

    @Override
    public String getCategory() {
        return "Reference Journal";
    }

    @Override
    public String getSpecOrStockInfo() {
        return "Min Alert: " + minAlertLimit + " copies";
    }

    @Override
    public String getStatus() {
        if (isLowStock()) {
            return "Low Copies (" + availableCopies + " left)";
        }
        return "In Shelf (" + availableCopies + " copies)";
    }

    @Override
    public String toCSV() {
        return String.join(",", "Reference Journal", getItemId(), getTitle(), getAuthorOrPublisher(), getShelfLocation(), String.valueOf(availableCopies), String.valueOf(minAlertLimit));
    }
}