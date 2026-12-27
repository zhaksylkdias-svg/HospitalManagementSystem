# HospitalManagementSystem

A Java console application for viewing patients, doctors, departments and appointments. You can find a person by ID, charge a patient, record a payment and change a doctor's specialization. The program starts with three fictional patients, three doctors, two departments and three appointments. All data stays in memory and resets on restart.

[UML class diagram](docs/hospital-uml.png) · [Test results](docs/test-results.md) · [Java source](src/hospital)

## Run in IntelliJ IDEA

1. Open the repository folder in IntelliJ IDEA. If prompted, create a Java project from the existing sources.
2. In **File → Project Structure**, select JDK 17 or newer. The project uses only the Java standard library.
3. If needed, right-click `src` and select **Mark Directory as → Sources Root**. Mark `test` as **Test Sources Root**.
4. Open [Main.java](src/hospital/Main.java) and run `Main.main()` using the green arrow. Type each response in the Run console and press Enter.

## Run from a terminal

From the repository root on macOS or Linux, run

```sh
javac --release 17 -encoding UTF-8 -d out/classes src/hospital/*.java
java -cp out/classes hospital.Main
```

## Try the menu

At startup, patients have IDs 1–3 and doctors have IDs 4–6. Use a decimal point for amounts in Kazakhstani tenge (KZT).

| Choice | Action | Input after choosing |
| --- | --- | --- |
| 1 | List patients and balances | None |
| 2 | List doctors and specializations | None |
| 3 | List departments and their doctors | None |
| 4 | Show appointments, participants and details | None |
| 5 | Find a person | Person ID |
| 6 | Add a charge | Patient ID, then amount |
| 7 | Pay a bill | Patient ID, then amount |
| 8 | Update a specialization | Doctor ID, then new specialization |
| 0 | Exit | None |

### See a shared reference in action

Choose **4** and find Aida's appointment with Arman Sapar in room 204. It shows **Neurology**. Choose **8**, enter **4** as the doctor ID and type **Pediatric neurology**. Choose **4** again. The same appointment now displays the new specialization. Option **3** shows the change in the specialist clinic too.

### Reproduce the billing example

Start a fresh session. Aida (ID 1) owes 5,000 KZT. Enter each value on its own line.

| Menu choice | Patient ID | Amount | Outcome |
| --- | --- | --- | --- |
| 6 | 1 | 2000 | Charge accepted. Balance 7,000 KZT |
| 7 | 1 | 3000 | Payment accepted. Balance 4,000 KZT |
| 7 | 1 | 5000 | Payment rejected. Balance remains 4,000 KZT |

## How the model works

- **Inheritance and overriding.** `Person` is the direct superclass of `Patient` and `Doctor`. Since `Person` extends `Object` implicitly, `Object` is their indirect superclass. At startup, `Main` calls `displayInfo()` on each element of a `Person[]`. Java selects the override for the actual object. Both subclasses also extend the description returned by `Person.toString()`, which overrides `Object.toString()`.
- **Access and validation.** The shared static ID counter starts at 1. There is no ID setter. `Doctor.appointmentLabel()` reads the protected `id` directly and gets the private name through `getName()`. Its package-private visibility lets `Appointment` call it. The package also shares `Person.hasText()`. Invalid constructor values fall back to `Unknown`, `Not assigned` or zero. Invalid setters return `false` and keep the previous value. Ages range from 0 to 120 inclusive.
- **Billing.** `Patient` implements `Billable`. Only `addCharge` and `payBill` can change the balance after construction. Both reject zero, negative and nonfinite amounts. A charge must keep the balance finite, and a payment cannot exceed it. The field is a `double`. Decimal arithmetic with `BigDecimal.valueOf` avoids common rounding errors such as a residual balance after charging 0.10 and 0.20 and paying 0.30.
- **Association.** Each appointment references one existing patient and one existing doctor. A person can have multiple appointments.
- **Aggregation.** A department holds an array of independently created doctors. Copying the array protects its membership while preserving the doctor references.
- **Composition.** Each appointment creates one immutable `AppointmentDetails` object and keeps it in a private final field. Date, time, room and reason must all be nonblank.

![UML class diagram of the hospital domain and Billable interface](docs/hospital-uml.png)

## Run the tests

Run [HospitalTests.main()](test/hospital/HospitalTests.java) in IntelliJ IDEA or use a fresh Java process from the repository root.

```sh
javac --release 17 -encoding UTF-8 -d out/tests src/hospital/*.java test/hospital/*.java
java -cp out/tests hospital.HospitalTests
```

The runner exercises the console with scripted input and checks the domain classes directly. A failed check raises an `AssertionError`. The [recorded results](docs/test-results.md) list each input, expectation and observed result. To regenerate that report after a successful run, redirect the runner's output to `docs/test-results.md`.
