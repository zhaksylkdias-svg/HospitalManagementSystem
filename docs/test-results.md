# HospitalManagementSystem test results

Run with Java 27. The menu runs first, so the six sample people have IDs 1 to 6.

## One menu session in order (commas separate input lines)

| Input or action | Expected | Actual | Result |
| --- | --- | --- | --- |
| Startup, count patient and doctor rows | 3 and 3 | 3 and 3 | Pass |
| 1, count patients and doctors | 3 and 0 | 3 and 0 | Pass |
| 2, count patients and doctors | 0 and 3 | 0 and 3 | Pass |
| 3, count departments and doctors | 2 and 3 | 2 and 3 | Pass |
| 4, count appointment rooms and patient/doctor pairs | 3 and 3 | 3 and 3 | Pass |
| 4, appointment includes doctor #4 in Neurology | true | true | Pass |
| 5, 2 finds Marat | true | true | Pass |
| 5, 999 reports missing person | true | true | Pass |
| 5, bad reports invalid ID | true | true | Pass |
| 6, 3, 1250.75 adds a charge | true | true | Pass |
| 7, 3, 1300 rejects overpayment and preserves 1250.75 | true | true | Pass |
| 7, 3, 250.75 accepts payment and leaves 1000 | true | true | Pass |
| 6, 4 requests a patient ID | true | true | Pass |
| 8, 1 requests a doctor ID | true | true | Pass |
| 8, 4, spaces rejects blank specialization | true | true | Pass |
| 8, 4, Pediatric neurology succeeds | true | true | Pass |
| 4 shows the updated doctor on the same appointment | true | true | Pass |
| 6, 3, abc reports invalid amount | true | true | Pass |
| 7, 3, 10 20 rejects extra tokens | true | true | Pass |
| 6, 3, NaN rejects nonfinite charge | true | true | Pass |
| 5, 3 still shows 1000 | true | true | Pass |
| q, 9, blank line, 1 2 each report an invalid option | 4 | 4 | Pass |
| 0 exits | Goodbye. | Goodbye. | Pass |
| New session ends during ID prompt without exception | true | true | Pass |

## Construction, IDs and setters

| Input or action | Expected | Actual | Result |
| --- | --- | --- | --- |
| Consecutive IDs across Person, Person, Patient, Doctor | true | true | Pass |
| Person() and Person(spaces, -1) | Unknown 0, Unknown 0 | Unknown 0, Unknown 0 | Pass |
| Patient() diagnosis and balance | Not assigned 0.0 | Not assigned 0.0 | Pass |
| Doctor() specialization and salary | Not assigned 0.0 | Not assigned 0.0 | Pass |
| Patient(null, 121, spaces, NaN) | Unknown 0 Not assigned 0.0 | Unknown 0 Not assigned 0.0 | Pass |
| Doctor(Nuri, 37, null, Infinity) | Nuri 37 Not assigned 0.0 | Nuri 37 Not assigned 0.0 | Pass |
| Negative initial balance and salary | 0.0, 0.0 | 0.0, 0.0 | Pass |
| Accept age boundaries 0 and 120 | true | true | Pass |
| Set Mira, then reject null, spaces, ages -1 and 121 | false false false false Mira 120 | false false false false Mira 120 | Pass |
| Set Flu, then reject null and blank diagnoses | false false Flu | false false Flu | Pass |
| Set Radiology, then reject null and blank specializations | false false Radiology | false false Radiology | Pass |
| Set salary to -1.0 after 500000 | false 500000.0 | false 500000.0 | Pass |
| Set salary to NaN after 500000 | false 500000.0 | false 500000.0 | Pass |
| Set salary to Infinity after 500000 | false 500000.0 | false 500000.0 | Pass |
| Set salary to -Infinity after 500000 | false 500000.0 | false 500000.0 | Pass |
| Accept salary 0 | true 0.0 | true 0.0 | Pass |

## Assignment billing sequence, starting balance 5000 KZT

| Input or action | Expected | Actual | Result |
| --- | --- | --- | --- |
| Charge 2000 to 5000 | true 7000.0 | true 7000.0 | Pass |
| Pay 3000 from 7000 | true 4000.0 | true 4000.0 | Pass |
| Pay 5000 from 4000 | false 4000.0 | false 4000.0 | Pass |

## Billable reference, starting balance 100 KZT

| Input or action | Expected | Actual | Result |
| --- | --- | --- | --- |
| Charge 0.0, then pay 0.0, check balance | false false 100.0 | false false 100.0 | Pass |
| Charge -1.0, then pay -1.0, check balance | false false 100.0 | false false 100.0 | Pass |
| Charge NaN, then pay NaN, check balance | false false 100.0 | false false 100.0 | Pass |
| Charge Infinity, then pay Infinity, check balance | false false 100.0 | false false 100.0 | Pass |
| Charge -Infinity, then pay -Infinity, check balance | false false 100.0 | false false 100.0 | Pass |
| Charge 25.50 | true 125.5 | true 125.5 | Pass |
| Pay 125.51 | false 125.5 | false 125.5 | Pass |
| Pay full 125.50 | true 0.0 | true 0.0 | Pass |
| Charge 0.10 and 0.20, pay 0.30 | true true true 0.0 | true true true 0.0 | Pass |
| Charge Double.MAX_VALUE on top of Double.MAX_VALUE | false 1.7976931348623157E308 | false 1.7976931348623157E308 | Pass |

## Object references and display

| Input or action | Expected | Actual | Result |
| --- | --- | --- | --- |
| Change both incoming and returned arrays, original doctor still present | true | true | Pass |
| Two appointments reuse people and own different details | true | true | Pass |
| Read date, time, room and reason | 2027-02-08 09:30 204 Review | 2027-02-08 09:30 204 Review | Pass |
| Blank date rejected | true | true | Pass |
| Null time rejected | true | true | Pass |
| Empty room rejected | true | true | Pass |
| Blank reason rejected | true | true | Pass |
| Update one doctor and display both appointments and department | 3 | 3 | Pass |
| Object.toString dispatch includes inherited and patient fields | true | true | Pass |

**62 checks passed.**
