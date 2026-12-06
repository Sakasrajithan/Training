import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter cache capacity: ");
        int capacity = sc.nextInt();
        if (capacity <= 0) {
            System.out.println("Invalid capacity.");
            sc.close();
            return;
        }
        LRUCache cache = new LRUCache(capacity);
        while (true) {
            System.out.println("\n--- LRU CACHE SYSTEM ---");
            System.out.println("1. Insert Data");
            System.out.println("2. Retrieve Data");
            System.out.println("3. Display Cache");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    System.out.print("Enter key: ");
                    int key = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter value: ");
                    String value = sc.nextLine();
                    cache.put(key, value);
                    break;
                case 2:
                    System.out.print("Enter key: ");
                    cache.get(sc.nextInt());
                    break;
                case 3:
                    cache.display();
                    break;
                case 4:
                    System.out.println("Program terminated.");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
