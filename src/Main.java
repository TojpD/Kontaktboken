import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;


public class Main {

    private ArrayList<Contact> contacts = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);

    private Path file = Path.of("Contacts.json");
    // setPrettyPrinting gör så att filen får radbrytningar och blir lättare att läsa
    private Gson gson = new GsonBuilder().setPrettyPrinting().create();

    void main() {
        // Läser in sparade kontakter innan menyn visas
        loadContacts();
        boolean running = true;

        while (running) {
            showMenu();
            int choice = readChoice();
            IO.println();

            switch (choice) {
                case 1 -> showContactList();
                case 2 -> showSpecificContact();
                case 3 -> addContact();
                case 4 -> editContact();
                case 5 -> removeContact();
                case 6 -> running = false;
                default -> IO.println("Ogiltigt val, försök igen!");

            }
            IO.println();
        }
    }

    private int readChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) { // parseInt ger fel när texten inte är heltal
            return -1; // -1 är inget giltigt val så det fångas av default
        }
    }

    private void showMenu() {
        IO.println("=====Kontakter=====");
        IO.println("1. Visa alla kontakter");
        IO.println("2. Visa specifik kontakt");
        IO.println("3. Lägg till ny kontakt");
        IO.println("4. Redigera kontakt");
        IO.println("5. Ta bort kontakt");
        IO.println("6. Avsluta");
        IO.print("Val: ");
    }

    private void addContact() {
        IO.println("Ange information om ny kontakt");
        IO.println("Namn:");
        String name = scanner.nextLine();

        // isBlank kollar om namnet är tomt eller bara mellanslag
        while (name.isBlank()) {
            IO.println("Namn får inte lämnas tomt, försök igen!");
            name = scanner.nextLine();
        }

        IO.println("E-post:");
        String email = scanner.nextLine();

        while (email.isBlank()) {
            IO.println("E-post får inte lämnas tomt, försök igen!");
            email = scanner.nextLine();
        }

        IO.println("Telefonnummer:");
        String phoneNumber = scanner.nextLine();

        while (phoneNumber.isBlank()) {
            IO.println("Telefonnummer får inte lämnas tomt, försök igen!");
            phoneNumber = scanner.nextLine();
        }
        // Skapar ett nytt Contact objekt och lägger till det i kontaktlistan.
        contacts.add(new Contact(name, email, phoneNumber));
        // Sparar kontakten vid varje ändring
        saveContacts();
        IO.println("Kontakten har lagts till");
        IO.println();
    }

    // Visar en lista av alla kontaker med deras kontakt-ID + namn
    // For-loop går igenom ArrayList och visar ID från 1 istället för 0
    private void showContactList(){
        // Kontrollerar om kontaktlistan är tom.
        if (contacts.isEmpty()) {
            IO.println("Kontaktboken är tom.");
            IO.println("");
            return;
        }

        for (int i = 0; i < contacts.size(); i++){
            Contact contact = contacts.get(i);
            IO.println("Kontakt-ID: " + (i + 1));
            IO.println("Namn: " + contact.getName());
            IO.println("-------------");
        }
    }
    private void showSpecificContact() {
        Contact contact = selectedContact();

        if (contact == null) {
            return;
        }
        printContact(contact);
        IO.println();
    }

    private void printContact(Contact contact) {
        IO.println("-------------");
        IO.println("Namn: " + contact.getName());
        IO.println("E-post: " + contact.getEmail());
        IO.println("Telefonnummer: " + contact.getPhoneNumber());
    }

    // Användaren väljer kontakt via kontakt-ID
    private Contact selectedContact() {
        if (contacts.isEmpty()) {
            IO.println("Kontaktboken är tom.");
            IO.println("");
            return null;
        }
        showContactList();
        IO.println("Välj en kontakt via kontakt-ID:");

        int choice = readChoice();

        if (choice < 1 || choice > contacts.size()) {
            IO.println("Kontakten finns inte");
            return null;
        }
        // ID 1 motsvarar index 0 i listan.
        return contacts.get(choice - 1);
    }

    private void removeContact() {

        Contact contact = selectedContact();
        if (contact == null) {
            return;
        }

        // Tar bort den valda kontakten från listan.
        contacts.remove(contact);
        saveContacts();
        IO.println(contact.getName() + " har tagits bort.");
        IO.println();
    }

    private void editContact() {
        Contact contact = selectedContact();

        if (contact == null) {
            return;
        }
        IO.println("Kontaktuppgifter");
        printContact(contact);

        // Lämnas fältet tomt så behålls gamla värdet
        // Setter anropas bara om något skrivits
        IO.println("Nytt namn (Klicka enter för att behålla nuvarande namn)");
        String name = scanner.nextLine();
        if (!name.isBlank()) {
            contact.setName(name);
        }

        IO.println("Ny E-post (Klicka enter för att behålla nuvarande E-post)");
        String email = scanner.nextLine();
        if (!email.isBlank()) {
            contact.setEmail(email);
        }

        IO.println("Nytt telefonnummer (Klicka enter för att behålla nuvarande nummer)");
        String phoneNumber = scanner.nextLine();
        if (!phoneNumber.isBlank()) {
            contact.setPhoneNumber(phoneNumber);
        }
        IO.println("Kontakten har uppdaterats");
        IO.println();
        saveContacts();
    }

    // Sparar listan till JSON
    void saveContacts() {
        try {
            Files.writeString(file, gson.toJson(contacts));
        } catch (IOException e) {
            IO.println("Kunde inte spara");
        }
    }

    // Läser in kontakter från JSON vid start
    void loadContacts() {
        if (!Files.exists(file)) {
            return;
        }

        try {
            String text = Files.readString(file);
            // Contact[].class talar om för Gson att JSON ska bli array av Contact
            Contact[] array = gson.fromJson(text, Contact[].class);
            if (array == null) {
                return;
            }
            for (Contact contact : array) {
                contacts.add(contact);
                }
         } catch(IOException e) {
                IO.println("Kunde inte läsa filen");

            }
        }
    }


