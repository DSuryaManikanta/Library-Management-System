import java.util.ArrayList;
import java.util.Scanner;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Calendar;

class Book {
    private String bookId;
    private String title;
    private String author;
    private String category;
    private boolean isAvailable;
    private String issuedTo;
    private Date issueDate;
    private Date returnDate;
    
    public Book(String bookId, String title, String author, String category) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isAvailable = true;
        this.issuedTo = null;
        this.issueDate = null;
        this.returnDate = null;
    }
    
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return isAvailable; }
    public String getIssuedTo() { return issuedTo; }
    public Date getIssueDate() { return issueDate; }
    public Date getReturnDate() { return returnDate; }
    
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    
    public boolean issueBook(String userId) {
        if (isAvailable) {
            this.isAvailable = false;
            this.issuedTo = userId;
            this.issueDate = new Date();
            
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(issueDate);
            calendar.add(Calendar.DAY_OF_MONTH, 14);
            this.returnDate = calendar.getTime();
            
            return true;
        }
        return false;
    }
    
    public boolean returnBook() {
        if (!isAvailable) {
            this.isAvailable = true;
            this.issuedTo = null;
            this.issueDate = null;
            this.returnDate = null;
            return true;
        }
        return false;
    }
    
    public boolean isOverdue() {
        if (!isAvailable && returnDate != null) {
            return new Date().after(returnDate);
        }
        return false;
    }
    
    public long getDaysOverdue() {
        if (isOverdue()) {
            long diffInMillies = new Date().getTime() - returnDate.getTime();
            return diffInMillies / (1000 * 60 * 60 * 24);
        }
        return 0;
    }
    
    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String status = isAvailable ? "Available" : "Issued to " + issuedTo;
        String dates = "";
        
        if (!isAvailable && issueDate != null && returnDate != null) {
            dates = " (Issue: " + sdf.format(issueDate) + ", Due: " + sdf.format(returnDate) + ")";
            if (isOverdue()) {
                dates += " [OVERDUE by " + getDaysOverdue() + " days]";
            }
        }
        
        return String.format("ID: %-6s | Title: %-25s | Author: %-20s | Category: %-15s | Status: %s%s", 
                           bookId, title, author, category, status, dates);
    }
}

class User {
    private String userId;
    private String name;
    private String email;
    private String phoneNumber;
    private ArrayList<String> issuedBooks;
    private int maxBooksAllowed;
    
    public User(String userId, String name, String email, String phoneNumber) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.issuedBooks = new ArrayList<String>();
        this.maxBooksAllowed = 3; 
    }
    
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public ArrayList<String> getIssuedBooks() { return issuedBooks; }
    public int getMaxBooksAllowed() { return maxBooksAllowed; }
    
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setMaxBooksAllowed(int maxBooksAllowed) { this.maxBooksAllowed = maxBooksAllowed; }
    
    public boolean issueBook(String bookId) {
        if (issuedBooks.size() < maxBooksAllowed) {
            issuedBooks.add(bookId);
            return true;
        }
        return false;
    }
    
    public boolean returnBook(String bookId) {
        return issuedBooks.remove(bookId);
    }
    
    public boolean hasReachedLimit() {
        return issuedBooks.size() >= maxBooksAllowed;
    }
    
    public int getIssuedBooksCount() {
        return issuedBooks.size();
    }
    
    @Override
    public String toString() {
        return String.format("ID: %-8s | Name: %-20s | Email: %-25s | Phone: %-12s | Books: %d/%d", 
                           userId, name, email, phoneNumber, issuedBooks.size(), maxBooksAllowed);
    }
}

class Library {
    private ArrayList<Book> books;
    private ArrayList<User> users;
    private String libraryName;
    
    public Library(String libraryName) {
        this.libraryName = libraryName;
        this.books = new ArrayList<Book>();
        this.users = new ArrayList<User>();
    }
    
    public boolean addBook(Book book) {
        for (Book existingBook : books) {
            if (existingBook.getBookId().equals(book.getBookId())) {
                return false; 
            }
        }
        books.add(book);
        return true;
    }
    
    public boolean addUser(User user) {
        for (User existingUser : users) {
            if (existingUser.getUserId().equals(user.getUserId())) {
                return false; 
            }
        }
        users.add(user);
        return true;
    }
    
    public Book findBookById(String bookId) {
        for (Book book : books) {
            if (book.getBookId().equals(bookId)) {
                return book;
            }
        }
        return null;
    }
    
    public User findUserById(String userId) {
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }
    
    public boolean issueBook(String bookId, String userId) {
        Book book = findBookById(bookId);
        User user = findUserById(userId);
        
        if (book == null) {
            System.out.println("Error: Book not found!");
            return false;
        }
        
        if (user == null) {
            System.out.println("Error: User not found!");
            return false;
        }
        
        if (!book.isAvailable()) {
            System.out.println("Error: Book is already issued!");
            return false;
        }
        
        if (user.hasReachedLimit()) {
            System.out.println("Error: User has reached maximum book limit (" + user.getMaxBooksAllowed() + ")!");
            return false;
        }
        
        if (book.issueBook(userId) && user.issueBook(bookId)) {
            System.out.println("Book issued successfully!");
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            System.out.println("Issue Date: " + sdf.format(book.getIssueDate()));
            System.out.println("Return Date: " + sdf.format(book.getReturnDate()));
            return true;
        }
        
        return false;
    }
    
    public boolean returnBook(String bookId) {
        Book book = findBookById(bookId);
        
        if (book == null) {
            System.out.println("Error: Book not found!");
            return false;
        }
        
        if (book.isAvailable()) {
            System.out.println("Error: Book is not currently issued!");
            return false;
        }
        
        User user = findUserById(book.getIssuedTo());
        
        if (user != null && book.returnBook() && user.returnBook(bookId)) {
            System.out.println("Book returned successfully!");
            
            if (book.isOverdue()) {
                System.out.println("Note: Book was overdue by " + book.getDaysOverdue() + " days.");
            }
            
            return true;
        }
        
        return false;
    }
    
    public ArrayList<Book> searchBooksByTitle(String title) {
        ArrayList<Book> results = new ArrayList<Book>();
        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(title.toLowerCase())) {
                results.add(book);
            }
        }
        return results;
    }
    
    public ArrayList<Book> searchBooksByAuthor(String author) {
        ArrayList<Book> results = new ArrayList<Book>();
        for (Book book : books) {
            if (book.getAuthor().toLowerCase().contains(author.toLowerCase())) {
                results.add(book);
            }
        }
        return results;
    }
    
    public ArrayList<Book> getAvailableBooks() {
        ArrayList<Book> availableBooks = new ArrayList<Book>();
        for (Book book : books) {
            if (book.isAvailable()) {
                availableBooks.add(book);
            }
        }
        return availableBooks;
    }
    
    public ArrayList<Book> getIssuedBooks() {
        ArrayList<Book> issuedBooks = new ArrayList<Book>();
        for (Book book : books) {
            if (!book.isAvailable()) {
                issuedBooks.add(book);
            }
        }
        return issuedBooks;
    }
    
    public ArrayList<Book> getOverdueBooks() {
        ArrayList<Book> overdueBooks = new ArrayList<Book>();
        for (Book book : books) {
            if (book.isOverdue()) {
                overdueBooks.add(book);
            }
        }
        return overdueBooks;
    }
    
    public void displayAllBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available in the library!");
            return;
        }
        
        System.out.println("\n--- ALL BOOKS IN " + libraryName.toUpperCase() + " ---");
        System.out.println(repeatString("-", 120));
        for (Book book : books) {
            System.out.println(book);
        }
        System.out.println(repeatString("-", 120));
        System.out.println("Total Books: " + books.size());
    }
    
    public void displayAllUsers() {
        if (users.isEmpty()) {
            System.out.println("No users registered in the library!");
            return;
        }
        
        System.out.println("\n--- ALL REGISTERED USERS ---");
        System.out.println(repeatString("-", 100));
        for (User user : users) {
            System.out.println(user);
        }
        System.out.println(repeatString("-", 100));
        System.out.println("Total Users: " + users.size());
    }
    
    public void displayStatistics() {
        System.out.println("\n--- LIBRARY STATISTICS ---");
        System.out.println(repeatString("=", 50));
        System.out.println("Library Name: " + libraryName);
        System.out.println("Total Books: " + books.size());
        System.out.println("Available Books: " + getAvailableBooks().size());
        System.out.println("Issued Books: " + getIssuedBooks().size());
        System.out.println("Overdue Books: " + getOverdueBooks().size());
        System.out.println("Total Users: " + users.size());
        
        int usersWithBooks = 0;
        for (User user : users) {
            if (user.getIssuedBooksCount() > 0) {
                usersWithBooks++;
            }
        }
        System.out.println("Users with Books: " + usersWithBooks);
        System.out.println(repeatString("=", 50));
    }
    
    public String getLibraryName() {
        return libraryName;
    }
    
    public int getTotalBooksCount() {
        return books.size();
    }
    
    public int getTotalUsersCount() {
        return users.size();
    }
    
    private String repeatString(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
}

public class LibraryManagementSystem {
    private static Library library;
    private static Scanner scanner = new Scanner(System.in);
    
    public static void initializeSampleData() {
        library.addBook(new Book("B001", "To Kill a Mockingbird", "Harper Lee", "Fiction"));
        library.addBook(new Book("B002", "1984", "George Orwell", "Dystopian Fiction"));
        library.addBook(new Book("B003", "Pride and Prejudice", "Jane Austen", "Romance"));
        library.addBook(new Book("B004", "The Great Gatsby", "F. Scott Fitzgerald", "Classic"));
        library.addBook(new Book("B005", "Java: The Complete Reference", "Herbert Schildt", "Programming"));
        library.addBook(new Book("B006", "Clean Code", "Robert C. Martin", "Programming"));
        
        library.addUser(new User("U001", "John Doe", "john.doe@email.com", "9876543210"));
        library.addUser(new User("U002", "Jane Smith", "jane.smith@email.com", "9876543211"));
        library.addUser(new User("U003", "Mike Johnson", "mike.j@email.com", "9876543212"));
        
        System.out.println("Sample data loaded successfully!");
        System.out.println("Books: 6, Users: 3");
    }
    
    public static void displayMainMenu() {
        System.out.println("\n" + repeatString("=", 60));
        System.out.println("        " + library.getLibraryName().toUpperCase() + " - MANAGEMENT SYSTEM");
        System.out.println(repeatString("=", 60));
        System.out.println("1.  Book Management");
        System.out.println("2.  User Management");
        System.out.println("3.  Issue Book");
        System.out.println("4.  Return Book");
        System.out.println("5.  Search Books");
        System.out.println("6.  View Available Books");
        System.out.println("7.  View Issued Books");
        System.out.println("8.  View Overdue Books");
        System.out.println("9.  Library Statistics");
        System.out.println("10. Exit");
        System.out.println(repeatString("=", 60));
        System.out.print("Choose an option (1-10): ");
    }
    
    public static void bookManagementMenu() {
        while (true) {
            System.out.println("\n--- BOOK MANAGEMENT ---");
            System.out.println("1. Add New Book");
            System.out.println("2. View All Books");
            System.out.println("3. Back to Main Menu");
            System.out.print("Choose option (1-3): ");
            
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                
                switch (choice) {
                    case 1:
                        addNewBook();
                        break;
                    case 2:
                        library.displayAllBooks();
                        break;
                    case 3:
                        return;
                    default:
                        System.out.println("Invalid choice! Please select 1-3.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
    }
    
    public static void userManagementMenu() {
        while (true) {
            System.out.println("\n--- USER MANAGEMENT ---");
            System.out.println("1. Add New User");
            System.out.println("2. View All Users");
            System.out.println("3. Back to Main Menu");
            System.out.print("Choose option (1-3): ");
            
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                
                switch (choice) {
                    case 1:
                        addNewUser();
                        break;
                    case 2:
                        library.displayAllUsers();
                        break;
                    case 3:
                        return;
                    default:
                        System.out.println("Invalid choice! Please select 1-3.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
    }
    
    public static void addNewBook() {
        System.out.println("\n--- ADD NEW BOOK ---");
        
        try {
            System.out.print("Enter Book ID: ");
            String bookId = scanner.nextLine().trim();
            
            if (bookId.isEmpty()) {
                System.out.println("Error: Book ID cannot be empty!");
                return;
            }
            
            System.out.print("Enter Book Title: ");
            String title = scanner.nextLine().trim();
            
            if (title.isEmpty()) {
                System.out.println("Error: Title cannot be empty!");
                return;
            }
            
            System.out.print("Enter Author Name: ");
            String author = scanner.nextLine().trim();
            
            if (author.isEmpty()) {
                System.out.println("Error: Author name cannot be empty!");
                return;
            }
            
            System.out.print("Enter Category: ");
            String category = scanner.nextLine().trim();
            
            if (category.isEmpty()) {
                category = "General"; 
            }
            
            Book newBook = new Book(bookId, title, author, category);
            
            if (library.addBook(newBook)) {
                System.out.println("Book added successfully!");
                System.out.println("Details: " + newBook);
            } else {
                System.out.println("Error: Book with ID '" + bookId + "' already exists!");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    public static void addNewUser() {
        System.out.println("\n--- ADD NEW USER ---");
        
        try {
            System.out.print("Enter User ID: ");
            String userId = scanner.nextLine().trim();
            
            if (userId.isEmpty()) {
                System.out.println("Error: User ID cannot be empty!");
                return;
            }
            
            System.out.print("Enter User Name: ");
            String name = scanner.nextLine().trim();
            
            if (name.isEmpty()) {
                System.out.println("Error: Name cannot be empty!");
                return;
            }
            
            System.out.print("Enter Email: ");
            String email = scanner.nextLine().trim();
            
            System.out.print("Enter Phone Number: ");
            String phone = scanner.nextLine().trim();
            
            User newUser = new User(userId, name, email, phone);
            
            if (library.addUser(newUser)) {
                System.out.println("User added successfully!");
                System.out.println("Details: " + newUser);
            } else {
                System.out.println("Error: User with ID '" + userId + "' already exists!");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    public static void issueBook() {
        System.out.println("\n--- ISSUE BOOK ---");
        
        System.out.print("Enter Book ID: ");
        String bookId = scanner.nextLine().trim();
        
        System.out.print("Enter User ID: ");
        String userId = scanner.nextLine().trim();
        
        library.issueBook(bookId, userId);
    }
    
    public static void returnBook() {
        System.out.println("\n--- RETURN BOOK ---");
        
        System.out.print("Enter Book ID to return: ");
        String bookId = scanner.nextLine().trim();
        
        library.returnBook(bookId);
    }
    
    public static void searchBooks() {
        System.out.println("\n--- SEARCH BOOKS ---");
        System.out.println("1. Search by Title");
        System.out.println("2. Search by Author");
        System.out.print("Choose search option (1-2): ");
        
        try {
            int choice = scanner.nextInt();
            scanner.nextLine(); 
            
            ArrayList<Book> results = new ArrayList<Book>();
            
            switch (choice) {
                case 1:
                    System.out.print("Enter title to search: ");
                    String title = scanner.nextLine().trim();
                    results = library.searchBooksByTitle(title);
                    break;
                case 2:
                    System.out.print("Enter author to search: ");
                    String author = scanner.nextLine().trim();
                    results = library.searchBooksByAuthor(author);
                    break;
                default:
                    System.out.println("Invalid choice!");
                    return;
            }
            
            if (results.isEmpty()) {
                System.out.println("No books found matching your search criteria.");
            } else {
                System.out.println("\nSearch Results:");
                System.out.println(repeatString("-", 120));
                for (Book book : results) {
                    System.out.println(book);
                }
                System.out.println(repeatString("-", 120));
                System.out.println("Total Results: " + results.size());
            }
            
        } catch (Exception e) {
            System.out.println("Invalid input!");
            scanner.nextLine();
        }
    }
    
    public static void displayAvailableBooks() {
        ArrayList<Book> availableBooks = library.getAvailableBooks();
        
        if (availableBooks.isEmpty()) {
            System.out.println("\nNo books are currently available!");
            return;
        }
        
        System.out.println("\n--- AVAILABLE BOOKS ---");
        System.out.println(repeatString("-", 120));
        for (Book book : availableBooks) {
            System.out.println(book);
        }
        System.out.println(repeatString("-", 120));
        System.out.println("Total Available Books: " + availableBooks.size());
    }
    
    public static void displayIssuedBooks() {
        ArrayList<Book> issuedBooks = library.getIssuedBooks();
        
        if (issuedBooks.isEmpty()) {
            System.out.println("\nNo books are currently issued!");
            return;
        }
        
        System.out.println("\n--- ISSUED BOOKS ---");
        System.out.println(repeatString("-", 120));
        for (Book book : issuedBooks) {
            System.out.println(book);
        }
        System.out.println(repeatString("-", 120));
        System.out.println("Total Issued Books: " + issuedBooks.size());
    }
    
    public static void displayOverdueBooks() {
        ArrayList<Book> overdueBooks = library.getOverdueBooks();
        
        if (overdueBooks.isEmpty()) {
            System.out.println("\nNo books are currently overdue!");
            return;
        }
        
        System.out.println("\n--- OVERDUE BOOKS ---");
        System.out.println(repeatString("-", 120));
        for (Book book : overdueBooks) {
            System.out.println(book);
        }
        System.out.println(repeatString("-", 120));
        System.out.println("Total Overdue Books: " + overdueBooks.size());
    }
    
    private static String repeatString(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    public static void main(String[] args) {
        System.out.println("Welcome to Library Management System!");
        System.out.println("====================================");
        
        System.out.print("Enter Library Name: ");
        String libraryName = scanner.nextLine();
        
        if (libraryName.trim().isEmpty()) {
            libraryName = "City Public Library"; 
        }
        
        library = new Library(libraryName);
        
        System.out.print("Load sample data for testing? (y/n): ");
        String loadSample = scanner.nextLine().trim().toLowerCase();
        
        if (loadSample.equals("y") || loadSample.equals("yes")) {
            initializeSampleData();
        }
        
        int choice;
        
        do {
            displayMainMenu();
            
            try {
                choice = scanner.nextInt();
                scanner.nextLine(); 
                
                switch (choice) {
                    case 1:
                        bookManagementMenu();
                        break;
                    case 2:
                        userManagementMenu();
                        break;
                    case 3:
                        issueBook();
                        break;
                    case 4:
                        returnBook();
                        break;
                    case 5:
                        searchBooks();
                        break;
                    case 6:
                        displayAvailableBooks();
                        break;
                    case 7:
                        displayIssuedBooks();
                        break;
                    case 8:
                        displayOverdueBooks();
                        break;
                    case 9:
                        library.displayStatistics();
                        break;
                    case 10:
                        System.out.println("\nThank you for using " + library.getLibraryName() + "!");
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice! Please select 1-10.");
                }
                
                if (choice != 10 && choice >= 1 && choice <= 9) {
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                }
                
            } catch (Exception e) {
                System.out.println("Error: Invalid input! Please enter a number (1-10).");
                scanner.nextLine(); 
                choice = 0; 
            }
            
        } while (choice != 10);
        
        scanner.close();
    }
}