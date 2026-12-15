# ✈ Airport Management System

A Java application that manages airport passengers and boarding using **hand-written data structures**: a linked list, a queue and a stack. It has a console version for testing and a **JavaFX** graphical interface with a red-white theme, an animated sorting demo and an aircraft seat map.

> Data Structures course project (CENG 201).

## Features

- **Passenger management:** add, remove, find and print passengers
- **Boarding queue:** boarding requests are served in first-come, first-served order
- **Boarding records:** completed boardings are stored so the last one can be undone
- **Sorting:** passengers are sorted by ticket class (First → Business → Economy)
- **Animated sorting:** the GUI shows every swap of the sorting step by step
- **Seat map:** boarded passengers get a seat in the zone of their ticket class, per flight

## Data Structures

| Class | Data structure | Principle | Used for |
|---|---|---|---|
| `PassengerList` | Singly linked list | Sequential nodes | Registered passengers |
| `BoardingQueue` | Queue | FIFO | Waiting boarding requests |
| `BoardingStack` | Stack | LIFO | Boarding history, undo |

All three are implemented from scratch with their own node classes. No `java.util` collections are used for the core logic.

## How It Works

1. Passengers are added to the `PassengerList`.
2. A boarding request is added to the end of the `BoardingQueue`.
3. When a request is processed, it is removed from the front of the queue and the passenger is looked up in the list.
4. If the passenger exists, a `BoardingRecord` is pushed onto the `BoardingStack`.
5. "Undo last boarding" pops the top record, and the seat on the seat map becomes free again.

## Project Structure

```
src/main/java/com/example/airport/
├── HelloApplication.java      # JavaFX user interface
└── model/
    ├── Passenger.java
    ├── Node.java
    ├── PassengerList.java     # linked list + sorting
    ├── BoardingRequest.java
    ├── BoardingQueue.java     # queue
    ├── BoardingRecord.java
    ├── BoardingStack.java     # stack
    ├── AirportSystem.java     # connects everything together
    └── TestScenario.java      # console test scenarios
```

## Getting Started

**Requirements**

- Java 21 or newer
- Maven (the Maven wrapper is included, so no separate installation is needed)

**Run the GUI**

```bash
git clone <repository-url>
cd <repository-folder>

# Windows
mvnw.cmd javafx:run

# macOS / Linux
./mvnw javafx:run
```

You can also open the project in IntelliJ IDEA and run `HelloApplication`.

## Using the Interface

- **Add Passenger / Add Request:** fill in the fields and press the button
- **Process Next Request:** takes the first request from the queue and boards the passenger
- **Undo Last Boarding (pop):** removes the most recent boarding record
- **Sort by Ticket Class:** plays the sorting animation, then sorts the real list
- **Seat Map:** choose a flight to see which seats are taken (hover over a seat for details)

## Screenshots

_Add screenshots of the Management and Seat Map views here._

```
![Management view](<img width="1917" height="1018" alt="Ekran görüntüsü 2026-12-15 175417" src="https://github.com/user-attachments/assets/739ed686-52ef-48cf-a1ba-047aabc33304" />)
![Seat map](<img width="1917" height="1016" alt="Ekran görüntüsü 2026-12-15 175401" src="https://github.com/user-attachments/assets/c2bd6cc5-ebc1-4bd1-bda9-97b9df8fc8c4" />)
```

## Technologies

- Java
- JavaFX
- Maven
