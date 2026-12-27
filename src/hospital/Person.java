package hospital;

public class Person {
    protected int id;
    private String name;
    private int age;
    private static int idGenerator = 1;

    public Person() {
        this("Unknown", 0);
    }

    public Person(String name, int age) {
        id = idGenerator++;
        this.name = hasText(name) ? name.strip() : "Unknown";
        this.age = isValidAge(age) ? age : 0;
    }

    // Shared within the hospital package, including Department and AppointmentDetails.
    static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static boolean isValidAge(int age) {
        return age >= 0 && age <= 120;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean setName(String name) {
        if (!hasText(name)) {
            return false;
        }
        this.name = name.strip();
        return true;
    }

    public int getAge() {
        return age;
    }

    public boolean setAge(int age) {
        if (!isValidAge(age)) {
            return false;
        }
        this.age = age;
        return true;
    }

    public void displayInfo() {
        System.out.println("Person " + this);
    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " | Age " + age;
    }
}
