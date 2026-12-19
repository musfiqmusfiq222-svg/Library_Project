package service;

import java.io.*;
import java.util.ArrayList;
import model.*;

public class LibraryService {
    private ArrayList<LibraryItem> items = new ArrayList<>();
    private final String FILE_NAME = "library_records.csv";

    public LibraryService() {
        loadFromCSV();
        if (items.isEmpty()) {
            seedDefaultData();
        }
    }

    private void seedDefaultData() {
        items.add(new AcademicBook("BK-101", "Object Oriented Programming", "Herbert Schildt", "Shelf A - Row 1", "978-0071808552", ""));
        items.add(new AcademicBook("BK-102", "Clean Code", "Robert C. Martin", "Shelf A - Row 2", "978-0132350884", "Sadia (252-35-102)"));
        items.add(new AcademicBook("BK-103", "Introduction to Algorithms", "Thomas H. Cormen", "Shelf B - Row 1", "978-0262033848", ""));
        items.add(new ReferenceJournal("JRN-201", "IEEE Software Magazine", "IEEE Press", "Rack C - Slot 1", 3, 5));
        items.add(new ReferenceJournal("JRN-202", "ACM Computing Surveys", "ACM Digital", "Rack C - Slot 2", 14, 5));
        items.add(new ReferenceJournal("JRN-203", "DIU Journal of Science", "DIU Press", "Rack D - Slot 1", 2, 4));
        saveToCSV();
    }

    public String generateNextId(String category) {
        String prefix = category.equals("Academic Book") ? "BK-" : "JRN-";
        int max = category.equals("Academic Book") ? 100 : 200;
        for (LibraryItem item : items) {
            if (item.getItemId().startsWith(prefix)) {
                try {
                    int num = Integer.parseInt(item.getItemId().substring(prefix.length()));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return prefix + (max + 1);
    }

    public void addItem(LibraryItem item) {
        items.add(item);
        saveToCSV();
    }

    public ArrayList<LibraryItem> getAllItems() {
        return items;
    }

    public LibraryItem searchById(String id) {
        for (LibraryItem item : items) {
            if (item.getItemId().equalsIgnoreCase(id)) {
                return item;
            }
        }
        return null;
    }

    public boolean updateItem(String id, LibraryItem updatedItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getItemId().equalsIgnoreCase(id)) {
                items.set(i, updatedItem);
                saveToCSV();
                return true;
            }
        }
        return false;
    }

    public boolean deleteItem(String id) {
        LibraryItem item = searchById(id);
        if (item != null) {
            items.remove(item);
            saveToCSV();
            return true;
        }
        return false;
    }

    public int getTotalCount() {
        return items.size();
    }

    public int getBorrowedCount() {
        int count = 0;
        for (LibraryItem item : items) {
            if (item instanceof AcademicBook && ((AcademicBook) item).isBorrowed()) {
                count++;
            }
        }
        return count;
    }

    public int getLowStockCount() {
        int count = 0;
        for (LibraryItem item : items) {
            if (item instanceof ReferenceJournal && ((ReferenceJournal) item).isLowStock()) {
                count++;
            }
        }
        return count;
    }

    private void saveToCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (LibraryItem item : items) {
                pw.println(item.toCSV());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadFromCSV() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 7) {
                    if (parts[0].equals("Academic Book")) {
                        items.add(new AcademicBook(parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]));
                    } else if (parts[0].equals("Reference Journal")) {
                        items.add(new ReferenceJournal(parts[1], parts[2], parts[3], parts[4], Integer.parseInt(parts[5]), Integer.parseInt(parts[6])));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}