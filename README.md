# Sports Management System

### A Java desktop application built around hierarchical data management, custom Trie indexing, reusable algorithms, and controlled ownership.

<p align="center">

**Java · Swing · Data Structures · Algorithms · Trie · Search · Sorting · OOP**

</p>

<p align="center">

A technical project focused on designing a maintainable data-management architecture while implementing core data structures and algorithms from the ground up.

</p>

---

## 📌 Overview

The **Sports Management System** is a Java Swing desktop application for managing a hierarchical sports domain:

```text
Sport
 └── Club
      └── Member
```

The project goes beyond basic CRUD functionality.

Its main focus is the design of a **layered data-management system** where:

* domain entities own their immediate children,
* a central `DataStore` coordinates global consistency,
* custom Trie structures provide indexed lookup,
* searching and sorting algorithms are reusable,
* modifications preserve index consistency,
* deletion propagates through the ownership hierarchy,
* and implementation details remain hidden behind controlled interfaces.

The result is a system designed around **separation of responsibility, controlled ownership, reusable algorithms, and explicit complexity tradeoffs**.

---

## ✨ Key Features

* 🏗️ Layered object-oriented architecture
* 🌳 Hierarchical `Sport → Club → Member` ownership
* 🔎 Custom Trie indexing for names and IDs
* ⚡ Indexed lookup independent of the number of stored entities
* 🔍 Linear and binary search
* 📊 Bubble, Selection, and Merge Sort
* 🔄 CRUD operations with consistency validation
* 🛡️ Duplicate ID and name detection
* ↩️ Rollback when multi-step updates fail
* 🗑️ Cascade deletion through the ownership hierarchy
* 🧩 Generic sorting using `Comparator`
* 🖥️ Java Swing graphical interface
* ♻️ Reusable algorithm implementations
* 📦 Master collections separated from indexing structures

---

# 🧠 Architecture

The system is organized around distinct responsibilities rather than placing all logic inside the GUI or domain objects.

```text
┌─────────────────────────────────────────────┐
│                  GUI Layer                  │
│                                             │
│               Java Swing UI                 │
│                                             │
│   Sports │ Clubs │ Members │ Search │ Sort │
└──────────────────────┬──────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────┐
│              Application Layer              │
│                                             │
│                  DataStore                  │
│                                             │
│ CRUD │ Validation │ Consistency │ Rollback │
└──────────────┬───────────────────┬──────────┘
               │                   │
               ▼                   ▼
┌──────────────────────┐   ┌───────────────────┐
│    Domain Layer      │   │    Index Layer    │
│                      │   │                   │
│ Sport                │   │     Name Trie     │
│  └── Club            │   │      ID Trie      │
│       └── Member     │   │                   │
└──────────────────────┘   └───────────────────┘
               │                   │
               └─────────┬─────────┘
                         ▼
┌─────────────────────────────────────────────┐
│              Algorithm Layer                │
│                                             │
│ Linear Search │ Binary Search               │
│ Bubble Sort   │ Selection Sort │ Merge Sort │
└─────────────────────────────────────────────┘
```

### Design principle

> **Each layer should know what it needs from another layer, not how that layer implements it.**

This keeps implementation details localized and prevents higher-level components from becoming tightly coupled to lower-level data structures.

---

# 🏗️ Ownership Model

The core domain follows a strict hierarchical ownership model:

```text
Sport
 │
 └── owns Clubs
       │
       └── owns Members
```

Each entity is responsible primarily for its **immediate children**.

### Sport

Responsible for its collection of:

```text
Club
```

### Club

Responsible for its collection of:

```text
Member
```

### Member

Maintains a reference to its parent:

```text
Club
```

This produces two complementary directions of relationship:

```text
Downward ownership

Sport → Club → Member
```

and:

```text
Upward references

Member → Club → Sport
```

The downward structure supports traversal and cascade operations, while upward references provide contextual parent information.

---

# 🎯 Why Ownership Is Controlled

A common architectural mistake is allowing every object to directly manipulate every other object.

For example, a `Sport` should not need to implement:

```text
addMember()
removeMember()
searchMember()
sortMember()
```

Those operations belong at the appropriate lower level.

Instead:

```text
Sport
 └── manages Clubs

Club
 └── manages Members
```

This keeps each interface smaller and limits how much each component must understand about the rest of the system.

The resulting structure is **compositional rather than globally interconnected**.

---

# 🗄️ DataStore

`DataStore` acts as the application's central consistency manager.

It coordinates:

* master entity collections,
* indexes,
* CRUD operations,
* validation,
* parent-child relationships,
* duplicate detection,
* cascade deletion,
* and multi-step updates.

Conceptually:

```text
                    DataStore
                       │
          ┌────────────┼────────────┐
          │            │            │
          ▼            ▼            ▼
     Master Lists   Name Trie     ID Trie
          │            │            │
          └────────────┼────────────┘
                       │
                       ▼
                Domain Objects
```

The important distinction is:

> **The domain objects model the relationships; `DataStore` coordinates global consistency.**

---

# 🔐 Data Consistency

Before inserting an entity, the system validates the relevant constraints.

Conceptually:

```text
Request insertion
       │
       ▼
Validate input
       │
       ▼
Check ID uniqueness
       │
       ▼
Check name uniqueness
       │
       ▼
Create entity
       │
       ▼
Update indexes
       │
       ▼
Attach to parent
       │
       ▼
Add to master collection
```

This prevents invalid or partially registered entities from entering the system.

The same principle applies when editing and deleting entities.

---

# 🌳 Custom Trie Indexing

The project implements a custom Trie rather than relying exclusively on built-in map structures.

Two global indexes are maintained:

```text
Name Trie
```

and:

```text
ID Trie
```

They collectively index all entity types:

```text
                 DataStore
                    │
          ┌─────────┴─────────┐
          ▼                   ▼
      Name Trie             ID Trie
          │                   │
    ┌─────┼─────┐       ┌─────┼─────┐
    ▼     ▼     ▼       ▼     ▼     ▼
  Sport  Club Member  Sport  Club Member
```

This avoids maintaining separate indexing infrastructure for every entity type.

---

# 🔍 Why Use a Trie?

A linear search over a collection has a worst-case complexity of:

```text
O(n)
```

where `n` is the number of stored entities.

A Trie instead follows the structure of the key itself.

For a key such as:

```text
FOOTBALL
```

the search follows approximately:

```text
F → O → O → T → B → A → L → L
```

The lookup therefore depends primarily on:

* the key length `L`,
* and the number of possible characters `Σ` at each level.

It does **not** require scanning every stored entity.

---

# ⚙️ Trie Complexity

Let:

* `n` = number of stored entities
* `L` = length of the searched key
* `Σ` = alphabet size

For the linked-sibling Trie implementation, lookup is approximately:

```text
O(L × Σ)
```

in the worst case.

For the application's constraints:

```text
Name alphabet ≤ 26 characters
ID alphabet ≤ 10 digits
```

and key lengths are bounded by the application's input constraints.

Therefore:

```text
Name lookup ≈ O(26L)
ID lookup   ≈ O(10L)
```

Because `L` and `Σ` are bounded independently of the number of entities, the Trie lookup cost is **effectively independent of `n` for this application's bounded input domain**.

### Important distinction

This project does **not** claim that Trie lookup is mathematically `O(1)` for arbitrary inputs.

The defensible statement is:

> **Trie operations are `O(L × Σ)`, and because key length and alphabet size are bounded by the application's constraints, their practical cost remains bounded as the number of stored entities grows.**

That distinction is important when analyzing algorithmic complexity correctly.

---

# 🧩 Trie Node Representation

The Trie does not allocate a fixed array of children at every node.

Instead, nodes use a linked-sibling representation conceptually similar to:

```text
TrieNode
├── value
├── firstChild
├── nextSibling
└── dataPointer
```

A level can therefore look like:

```text
A → B → C → D
```

rather than allocating something equivalent to:

```text
[A, B, C, D, E, F, ...]
```

for every node.

---

# 💾 Space-Time Tradeoff

The custom Trie deliberately makes a tradeoff.

### Fixed child-array Trie

```text
Node
 ├── A
 ├── B
 ├── C
 ├── ...
 └── Z
```

**Advantages**

* Direct child access

**Disadvantages**

* Many unused references can exist
* Memory usage grows with the allocated alphabet per node

### Linked-sibling Trie

```text
A → B → C
```

**Advantages**

* Only existing nodes are allocated
* Better suited to sparse character paths
* Avoids a full child-reference array at every node

**Disadvantages**

* Finding a character can require traversing sibling nodes

The implementation therefore trades some local traversal work for a more compact sparse representation.

---

# ➕ Trie Insertion

Insertion follows the key character-by-character.

```text
Input key
   │
   ▼
Validate / normalize
   │
   ▼
Traverse existing nodes
   │
   ├── Character exists
   │       ↓
   │    Continue
   │
   └── Character absent
           ↓
       Create node
           │
           ▼
     Reach terminal node
           │
           ▼
     Store object reference
```

If the terminal node already contains an object, the insertion is rejected as a duplicate.

---

# 🔎 Trie Search

Search follows the same path created during insertion.

For:

```text
FOOTBALL
```

the algorithm traverses:

```text
F
↓
O
↓
O
↓
T
↓
B
↓
A
↓
L
↓
L
↓
dataPointer
```

If the required path does not exist, the search terminates without scanning unrelated entities.

---

# 🗑️ Trie Deletion

Deletion must preserve nodes shared by other keys.

Suppose the Trie contains:

```text
A
└── B
    └── C
        └── data
```

After removing the key, the terminal data reference can be cleared.

Nodes are then pruned from the bottom upward only when they are no longer required.

A node can be removed when:

```text
dataPointer == null
```

and:

```text
no children
```

This prevents deletion of one key from destroying shared prefixes belonging to other keys.

---

# 🔗 Linked-Sibling Integrity

Sibling nodes are connected as linked lists.

For example:

```text
A → B → C
```

Deleting `B` requires reconnecting the list:

```text
A → C
```

Deleting the first node requires updating the parent:

```text
B → C
```

This makes deletion more complex than simply clearing a reference, but allows the sparse Trie representation to remain structurally correct.

---

# ✏️ Editing Indexed Data

The Trie intentionally exposes primitive operations rather than application-specific editing logic.

Its core responsibilities are:

```text
insert()
search()
delete()
```

An entity rename can therefore be expressed at the higher application layer as:

```text
delete(oldKey)
        ↓
modify object
        ↓
insert(newKey)
```

This keeps application semantics outside the data structure itself.

The Trie remains reusable.

---

# 🔄 Transaction-Style Updates

Changing an indexed property creates a consistency problem.

For example:

```text
Football
```

becomes:

```text
Soccer
```

The old index and new index must not become inconsistent.

Conceptually:

```text
        Edit Entity
             │
             ▼
      Remove old index
             │
             ▼
       Modify entity
             │
             ▼
      Insert new index
          /       \
         /         \
    Success       Failure
       │             │
       ▼             ▼
    Commit        Rollback
```

If a later step fails, the previous state can be restored.

This prevents partially completed updates from leaving the application with mismatched entity and index state.

---

# 🗑️ Cascade Deletion

The ownership hierarchy naturally defines the deletion hierarchy.

## Delete Member

```text
Member
  │
  ├── remove from indexes
  ├── remove from master collection
  └── remove from parent Club
```

## Delete Club

```text
Club
  │
  ├── delete Members
  │
  ├── remove from indexes
  ├── remove from master collection
  └── remove from parent Sport
```

## Delete Sport

```text
Sport
  │
  ├── delete Clubs
  │     │
  │     └── delete Members
  │
  ├── remove from indexes
  ├── remove from master collection
  └── remove from parent relationship
```

This ensures that deleting a parent does not leave orphaned child objects or stale index entries.

---

# 🔎 Searching

The system supports multiple search strategies because each has different assumptions and performance characteristics.

## 1. Trie Search

```text
Complexity: O(L × Σ)
```

Best suited for indexed name and ID lookup.

Its cost is primarily determined by the key rather than the number of entities.

---

## 2. Linear Search

```text
Complexity: O(n)
```

The collection is traversed sequentially:

```text
A → B → C → D → ...
```

Linear search requires no ordering and is useful when:

* the collection is unsorted,
* the dataset is small,
* or a complete scan is acceptable.

---

## 3. Binary Search

```text
Complexity: O(log n)
```

Binary search repeatedly eliminates approximately half of the remaining search space.

Its key requirement is that the searched collection is ordered according to the same comparison criterion used by the search.

---

# 📊 Sorting Algorithms

The project implements three classical sorting algorithms.

| Algorithm      | Time Complexity | Main Characteristic                |
| -------------- | --------------: | ---------------------------------- |
| Bubble Sort    |         `O(n²)` | Simple adjacent comparisons        |
| Selection Sort |         `O(n²)` | Repeated minimum/maximum selection |
| Merge Sort     |    `O(n log n)` | Divide-and-conquer                 |

These algorithms are implemented independently so their behavior and complexity can be studied and compared.

---

# 🧬 Generic Sorting

The sorting system is not tied to a specific entity type.

Conceptually:

```java
sort(list, comparator)
```

The algorithm can therefore operate on:

```text
Sport
Club
Member
```

without rewriting the sorting algorithm for each class.

The `Comparator` determines the ordering criterion.

For example:

```text
Sort Sports by name
Sort Clubs by name
Sort Members by score
Sort entities by another property
```

The algorithm remains unchanged.

This separates:

```text
How to sort
```

from:

```text
What ordering means
```

---

# 📋 Sorting Copies Instead of Master Collections

Sorting is performed on working copies rather than permanently modifying the master collections.

```text
Master Collection
       │
       ├── copy
       │
       ▼
 Working Collection
       │
       ▼
 Sorting Algorithm
       │
       ▼
 Sorted Result
```

This preserves the underlying application state.

It also allows different sorting algorithms or comparison criteria to be tested without permanently changing the order of the master data.

---

# 🔬 Search + Sort Pipeline

Binary search can be combined with sorting:

```text
Master Collection
       │
       ▼
     Copy
       │
       ▼
Selected Sort
       │
       ▼
Sorted Collection
       │
       ▼
Binary Search
```

This demonstrates an important algorithmic tradeoff:

> Binary search is fast per lookup, but requires an ordered dataset.

If sorting is performed only once and many searches follow, the preprocessing cost can become worthwhile.

---

# 📈 Complexity Summary

Let:

* `n` = number of entities
* `L` = key length
* `Σ` = alphabet size

| Operation      |   Complexity |
| -------------- | -----------: |
| Trie Search    |   `O(L × Σ)` |
| Trie Insert    |   `O(L × Σ)` |
| Trie Delete    |   `O(L × Σ)` |
| Linear Search  |       `O(n)` |
| Binary Search  |   `O(log n)` |
| Bubble Sort    |      `O(n²)` |
| Selection Sort |      `O(n²)` |
| Merge Sort     | `O(n log n)` |

### Application-specific observation

For the Trie:

```text
Σ ≤ 26 for names
Σ ≤ 10 for numeric IDs
```

and key length is bounded by application constraints.

Therefore, Trie operations remain bounded with respect to the number of stored entities.

This is fundamentally different from:

```text
Linear Search → O(n)
```

where the cost grows directly with the number of entities.

---

# ⚖️ Design Tradeoffs

The project deliberately does not attempt to optimize every metric simultaneously.

Instead, it makes explicit tradeoffs.

### Memory

Additional Trie indexes consume memory.

### Lookup

The indexes reduce the need for repeated linear scans.

### Implementation complexity

The custom Trie is more complex than using a built-in associative container.

### Reusability

The Trie provides an explicit abstraction that can be reused independently of the GUI.

### Maintainability

Separating indexing, domain objects, algorithms, and application coordination makes individual components easier to reason about.

The architecture therefore represents a deliberate tradeoff:

```text
More structural complexity
          ↓
Better indexing
          ↓
Less dependence on linear scans
```

---

# 🧱 Project Structure

```text
SportsManagementSystem/
│
├── src/
│   │
│   ├── Main.java
│   ├── DataStore.java
│   │
│   ├── entities/
│   │   ├── Sport.java
│   │   ├── Club.java
│   │   └── Member.java
│   │
│   ├── trie/
│   │   ├── Trie.java
│   │   └── TrieNode.java
│   │
│   ├── search/
│   │   └── SearchEngine.java
│   │
│   ├── sorting/
│   │   └── SortingAlgorithms.java
│   │
│   └── gui/
│       └── MainWindow.java
│
├── run.bat
├── README.md
└── ...
```

> **Note:** Adjust the tree above if the actual repository package structure differs. The README should describe the real repository rather than an idealized structure.

---

# 🛠️ Technology Stack

| Technology           | Purpose                               |
| -------------------- | ------------------------------------- |
| **Java**             | Core application language             |
| **Java Swing**       | Desktop graphical interface           |
| **OOP**              | Domain and architectural modeling     |
| **Generics**         | Reusable algorithms                   |
| **Comparator**       | Flexible sorting criteria             |
| **ArrayList / List** | Master collections and relationships  |
| **Custom Trie**      | Name and ID indexing                  |
| **Git / GitHub**     | Version control and source management |

---

# 🚀 Getting Started

## Requirements

* **JDK 17 or newer**
* Windows
* No external runtime libraries required if the project uses only the standard Java platform

## Run

From the project directory:

```bash
run.bat
```

Alternatively, compile and run the project using your preferred Java IDE or JDK tooling.

---

# 🖥️ Application

The graphical interface provides access to the major operations of the system:

```text
Sports
├── Create
├── Edit
├── Delete
└── Search

Clubs
├── Create
├── Edit
├── Delete
└── Search

Members
├── Create
├── Edit
├── Delete
└── Search

Algorithms
├── Linear Search
├── Binary Search
├── Bubble Sort
├── Selection Sort
└── Merge Sort
```

---

# 🎓 What This Project Demonstrates

This project demonstrates more than CRUD implementation.

### Data Structures

* Custom Trie
* Linked sibling representation
* Hierarchical object relationships
* Indexed data access

### Algorithms

* Linear Search
* Binary Search
* Bubble Sort
* Selection Sort
* Merge Sort

### Software Engineering

* Separation of responsibilities
* Encapsulation
* Abstraction boundaries
* Controlled ownership
* Reusable interfaces
* Centralized consistency management
* Rollback strategies
* Cascade operations

### Complexity Analysis

The project explicitly considers:

* Time complexity
* Space complexity
* Input bounds
* Search strategy
* Indexing tradeoffs
* Sorting preprocessing costs

---

# 💡 Engineering Principles

Several broader principles guided the design.

### 1. Separate ownership from coordination

Domain objects model their local relationships.

`DataStore` coordinates global consistency.

### 2. Keep abstractions small

A data structure should expose the operations required to use it without exposing its internal representation.

### 3. Reuse algorithms

Sorting and searching should operate on generic collections instead of being rewritten for every entity type.

### 4. Make invariants explicit

Operations should preserve relationships between:

```text
Master Collections
        ↕
Indexes
        ↕
Entity Relationships
```

### 5. Analyze the actual input domain

Complexity should be evaluated using realistic constraints rather than casually labeling an operation `O(1)`.

---

# 📐 Core Invariants

The system is designed around several consistency conditions.

For every valid entity:

```text
Entity exists in the master collection
```

and:

```text
Entity is represented by its required indexes
```

and:

```text
Parent-child relationships remain valid
```

For an indexed key:

```text
Key → Entity
```

must correspond to an existing entity.

Deletion and editing therefore require coordinated updates across multiple structures.

This is one reason why `DataStore` acts as the central consistency boundary.

---

# 🔭 Possible Future Improvements

Potential extensions include:

* Persistent database storage
* Unit and integration testing
* Automated benchmarking
* Prefix-based Trie search
* Case-insensitive indexing
* Serialization and import/export
* Database-backed persistence
* More advanced balanced search structures
* Concurrency support
* Automated invariant testing
* Performance profiling for larger datasets

These are **future directions**, not claims about functionality currently implemented.

---

# 📚 Project Context

This project was developed as a practical exercise in:

**Data Structures + Algorithms + Object-Oriented Programming + Software Design**

The goal was not merely to produce a working interface, but to understand how data structures and algorithms can be integrated into a larger software architecture.

The project therefore focuses on the relationship between:

```text
Data Structures
       +
Algorithms
       +
Architecture
       +
Consistency
       +
User Interface
```

rather than treating each topic as an isolated implementation exercise.

---

# 👨‍💻 About

I'm **Amr Ahmad**, a Computer Science student interested in:

* Software Engineering
* Data Structures & Algorithms
* Backend Development
* Databases
* Data Analysis
* Artificial Intelligence
* Computational problem solving

I enjoy building systems that require understanding **why** a design works, not just making the code produce the desired output.

My focus is on developing strong computer-science fundamentals and applying them to increasingly complex software and data systems.

---

# 🔗 Connect

**GitHub:**
https://github.com/Amr-Ahmad-dev

**LinkedIn:**
https://www.linkedin.com/in/amrahmadsalah

---

<p align="center">

### Built to explore how data structures, algorithms, and software architecture fit together.

**Java · Algorithms · Data Structures · OOP · Trie · Search · Sorting**

</p>
