<div align="center">

# Sports Management System

### Java · Data Structures · Algorithms · Object-Oriented Design

A desktop sports management application built around a custom Trie index, hierarchical ownership, reusable search and sorting algorithms, and centralized data consistency.
<br>
<p align="center">

<a href="https://github.com/Amr-Ahmad-dev">
<img src="https://img.shields.io/badge/GitHub-Amr--Ahmad--dev-181717?style=for-the-badge&logo=github&logoColor=white">
</a>

<a href="https://www.linkedin.com/in/amrahmad...">
<img src="https://img.shields.io/badge/LinkedIn-Amr_Ahmad-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white">
</a>

</p>
</br>
<br>

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square\&logo=openjdk\&logoColor=white)](https://www.oracle.com/java/)
[![Swing](https://img.shields.io/badge/GUI-Swing-4B6EAF?style=flat-square)](https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/module-summary.html)
[![Data Structures](https://img.shields.io/badge/Data_Structure-Custom_Trie-6C5CE7?style=flat-square)](#custom-trie)
[![Algorithms](https://img.shields.io/badge/Algorithms-Search_%26_Sorting-2E8B57?style=flat-square)](#algorithms)
[![Status](https://img.shields.io/badge/Status-Completed-2E8B57?style=flat-square)](#)

</div>

---

## At a glance

<table>
<tr>
<td width="25%" align="center">

**3**

<br>

Entity levels

<sub>Sport → Club → Member</sub>

</td>
<td width="25%" align="center">

**2**

<br>

Global indexes

<sub>Name + ID</sub>

</td>
<td width="25%" align="center">

**3**

<br>

Search strategies

<sub>Trie · Linear · Binary</sub>

</td>
<td width="25%" align="center">

**3**

<br>

Sorting algorithms

<sub>Bubble · Selection · Merge</sub>

</td>
</tr>
</table>

---

## What is this?

The **Sports Management System** is a Java Swing application for managing Sports, Clubs, and Members in a three-level hierarchy.

The project was designed as more than a CRUD interface. The main goal was to combine **data structures, algorithms, object-oriented design, and application-level consistency** into one working system.

The application maintains:

* a master collection of each entity type,
* a shared name index,
* a shared ID index,
* parent-child relationships,
* and reusable search and sorting operations.

The interesting part of the project is how these structures are kept synchronized.

---

## Architecture

<table>
<tr>
<th>Layer</th>
<th>Responsibility</th>
<th>Examples</th>
</tr>

<tr>
<td><b>GUI</b></td>
<td>User interaction and presentation</td>
<td>Java Swing</td>
</tr>

<tr>
<td><b>DataStore</b></td>
<td>Coordinates operations and consistency</td>
<td>CRUD · validation · indexes · rollback</td>
</tr>

<tr>
<td><b>Domain</b></td>
<td>Represents the sports hierarchy</td>
<td>Sport · Club · Member</td>
</tr>

<tr>
<td><b>Indexes</b></td>
<td>Provides key-based lookup</td>
<td>Name Trie · ID Trie</td>
</tr>

<tr>
<td><b>Algorithms</b></td>
<td>Search and ordering operations</td>
<td>Linear · Binary · Bubble · Selection · Merge</td>
</tr>
</table>

### The data model

<table>
<tr>
<td align="center"><b>Sport</b></td>
<td align="center">owns</td>
<td align="center"><b>Club</b></td>
<td align="center">owns</td>
<td align="center"><b>Member</b></td>
</tr>
</table>

The ownership rule is deliberately local:

> A `Sport` manages its Clubs. A `Club` manages its Members. `DataStore` coordinates operations that span multiple structures.

This avoids making the top-level entity responsible for every object beneath it.

---

## The central design

The application keeps two concepts separate:

<table>
<tr>
<td width="50%" valign="top">

### Domain ownership

Objects represent relationships:

```text
Sport
 └─ Club
     └─ Member
```

Used for:

* parent-child navigation
* cascade deletion
* local relationship management

</td>

<td width="50%" valign="top">

### Global indexing

`DataStore` maintains:

```text
Name Trie
ID Trie
```

Used for:

* duplicate detection
* indexed lookup
* keeping key-based access independent of collection size

</td>
</tr>
</table>

This gives the system a useful separation:

**objects own relationships; `DataStore` owns consistency.**

---

# Custom Trie

The project implements its own Trie rather than relying entirely on a built-in map.

There are two Trie indexes:

| Index         | Keys               |
| ------------- | ------------------ |
| **Name Trie** | Entity names       |
| **ID Trie**   | Entity identifiers |

Both indexes are shared across the three entity types.

That means the application does **not** need:

```text
SportNameTrie
ClubNameTrie
MemberNameTrie
```

and another three structures for IDs.

Instead:

```text
                 DataStore
                /         \
               /           \
        Name Trie          ID Trie
          / | \             / | \
       Sport Club Member  Sport Club Member
```

The terminal node stores the reference to the corresponding entity.

---

## Why a custom Trie?

A linear search through a collection has a worst-case cost of:

`O(n)`

where `n` is the number of stored objects.

The Trie follows the characters of the key instead.

For example:

```text
FOOTBALL

F → O → O → T → B → A → L → L
```

The search therefore depends on the key rather than scanning every entity.

For this implementation:

`O(L × Σ)`

where:

* `L` = key length
* `Σ` = alphabet size

The application uses a bounded alphabet:

* names → at most 26 relevant letters
* IDs → 10 digits

and the input length is bounded by the application's validation rules.

So the important practical property is:

> Increasing the number of stored Sports, Clubs, and Members does not directly increase the Trie path length for a particular key.

This is why the Trie is useful here.

---

## Trie node representation

The Trie uses a **first-child / next-sibling** representation rather than allocating a fixed child array for every node.

Conceptually, a node contains:

<table>
<tr>
<td><code>value</code></td>
<td>Character stored by the node</td>
</tr>
<tr>
<td><code>firstChild</code></td>
<td>First node representing the next character</td>
</tr>
<tr>
<td><code>nextSibling</code></td>
<td>Next character available at the same level</td>
</tr>
<tr>
<td><code>dataPointer</code></td>
<td>Entity associated with a complete key</td>
</tr>
</table>

A level can therefore look like:

```text
A → B → C → D
```

instead of reserving a complete 26-position child array for every node.

### The tradeoff

This representation saves unused child references, but character lookup within a level can require walking the sibling list.

So the design deliberately trades:

**less structural allocation**

for:

**more local traversal**

Given the small bounded alphabet of the application, that tradeoff is reasonable.

---

# Data consistency

One of the less visible parts of the project is that an entity does not live in only one place.

A valid entity may simultaneously exist in:

```text
Master Collection
      │
      ├── Name Trie
      │
      ├── ID Trie
      │
      └── Parent's child collection
```

The application therefore has to treat these structures as one logical state.

`DataStore` is responsible for coordinating changes between them.

### Insert

```text
Validate
   ↓
Check ID
   ↓
Check name
   ↓
Create object
   ↓
Update indexes
   ↓
Attach to parent
   ↓
Commit
```

The important part is that the object should not be considered successfully inserted if the supporting structures cannot be updated consistently.

---

# Editing indexed data

Changing an indexed property is not just a setter call.

Suppose:

```text
Football
```

becomes:

```text
Soccer
```

The old key must disappear from the index and the new key must be registered.

Conceptually:

```text
remove old index
       ↓
modify entity
       ↓
insert new index
```

If a later operation fails, the previous state can be restored.

This makes the edit operation behave like a small transaction at the application level.

The Trie itself remains unaware of this concept.

It only provides primitives such as:

```text
insert()
search()
delete()
```

`DataStore` composes those primitives into higher-level operations.

---

# Duplicate detection

Before insertion, the system checks the relevant indexes.

This protects the application's uniqueness constraints:

```text
ID already exists?
        → reject

Name already exists?
        → reject
```

The check happens before the new entity is committed to the master structures.

This also allows the same indexes to serve two purposes:

<table>
<tr>
<td><b>Lookup</b></td>
<td>Find an entity by its key</td>
</tr>
<tr>
<td><b>Validation</b></td>
<td>Determine whether a key is already occupied</td>
</tr>
</table>

---

# Cascade deletion

The ownership hierarchy determines how deletion propagates.

### Member

```text
Member
 ├─ remove from parent Club
 ├─ remove from master collection
 ├─ remove from Name Trie
 └─ remove from ID Trie
```

### Club

```text
Club
 ├─ delete its Members
 ├─ remove from parent Sport
 ├─ remove from master collection
 ├─ remove from Name Trie
 └─ remove from ID Trie
```

### Sport

```text
Sport
 ├─ delete its Clubs
 │    └─ delete their Members
 ├─ remove from master collection
 ├─ remove from Name Trie
 └─ remove from ID Trie
```

The important invariant is that deleting an object should not leave behind an orphaned child or stale index entry.

---

# Algorithms

The project contains separate implementations for searching and sorting.

<details>
<summary><b>Search algorithms</b></summary>

### Linear Search

**Complexity:** `O(n)`

Checks elements sequentially.

It does not require sorted data and is useful when the collection is small or unsorted.

### Binary Search

**Complexity:** `O(log n)`

Requires the searched collection to be ordered according to the same comparison criterion used by the search.

### Trie Search

**Complexity:** `O(L × Σ)`

Uses the custom indexes and depends primarily on the key rather than the number of stored entities.

</details>

<details>
<summary><b>Sorting algorithms</b></summary>

| Algorithm      |   Complexity |
| -------------- | -----------: |
| Bubble Sort    |      `O(n²)` |
| Selection Sort |      `O(n²)` |
| Merge Sort     | `O(n log n)` |

The algorithms use generic collections and comparators, allowing the same implementation to work with different entity types and sorting criteria.

For example:

```text
Sort Sports by name
Sort Clubs by name
Sort Members by name
Sort Members by score
```

The sorting algorithm does not need to know what the object represents.

</details>

---

# Search + Sort

Binary search creates a useful example of an algorithmic tradeoff.

The application can work on a copy of the master collection:

```text
Master Collection
       │
       └── copy
            ↓
       Sorting Algorithm
            ↓
       Sorted Collection
            ↓
       Binary Search
```

The original collection is not permanently reordered just to perform a search.

This also makes it possible to compare different sorting algorithms on the same underlying data.

---

# Complexity

For the main operations:

| Operation      |         Time |
| -------------- | -----------: |
| Trie Search    |   `O(L × Σ)` |
| Trie Insert    |   `O(L × Σ)` |
| Trie Delete    |   `O(L × Σ)` |
| Linear Search  |       `O(n)` |
| Binary Search  |   `O(log n)` |
| Bubble Sort    |      `O(n²)` |
| Selection Sort |      `O(n²)` |
| Merge Sort     | `O(n log n)` |

### About `O(1)`

The Trie is **not described as universally `O(1)`**.

Its theoretical cost depends on the key:

`O(L × Σ)`

However, this application places explicit bounds on `L` and `Σ`.

Therefore, with respect to the number of stored entities `n`, the Trie operation remains effectively bounded.

That is the useful property of the implementation—not a blanket claim that every Trie operation is mathematically constant time.

---

# Design decisions

<details>
<summary><b>Why keep master collections and indexes?</b></summary>

The collections are useful for traversal, displaying data, sorting, and general application operations.

The Tries provide indexed access.

They solve different problems, so keeping both avoids forcing every operation through a single structure.

</details>

<details>
<summary><b>Why use one Name Trie and one ID Trie?</b></summary>

The indexing logic is the same regardless of whether the indexed object is a Sport, Club, or Member.

Sharing the indexes avoids duplicating the same data structure implementation for each entity type.

</details>

<details>
<summary><b>Why use first-child / next-sibling nodes?</b></summary>

A fixed child array can allocate many references that are never used.

The linked representation stores only the nodes that actually occur.

The tradeoff is additional traversal within a sibling list.

</details>

<details>
<summary><b>Why are sorting operations performed on copies?</b></summary>

The master collections represent the application's underlying state.

Sorting a temporary copy allows the application to display or search ordered data without changing the original collection's ordering.

</details>

<details>
<summary><b>Why is edit implemented outside the Trie?</b></summary>

`edit()` is an application-level concept.

The Trie only needs primitive operations such as insertion and deletion.

`DataStore` can combine those primitives to implement a higher-level edit while handling consistency and rollback.

</details>

---

# Project Structure

```text
src/
├── entities/
│   ├── Sport.java
│   ├── Club.java
│   └── Member.java
│
├── trie/
│   ├── Trie.java
│   └── TrieNode.java
│
├── search/
│   └── SearchEngine.java
│
├── sorting/
│   └── SortingAlgorithms.java
│
├── gui/
│   └── MainWindow.java
│
├── DataStore.java
└── Main.java
```

The exact structure should match the repository if the package layout changes.

---

# Technology

| Technology           | Role                 |
| -------------------- | -------------------- |
| **Java 17+**         | Application language |
| **Java Swing**       | Desktop GUI          |
| **Generics**         | Reusable algorithms  |
| **Comparator**       | Flexible ordering    |
| **ArrayList / List** | Entity collections   |
| **Custom Trie**      | Name and ID indexing |
| **Git**              | Version control      |

---

# Running the project

### Requirements

* JDK 17 or newer
* Windows
* Standard Java libraries

### Run

If the repository contains the batch file:

```bash
run.bat
```

The project can also be opened and executed from a Java IDE using the application's main class.

---

# Screenshots

> Screenshots can be added here as the project evolves.

A useful README should eventually include **2–4 real screenshots** rather than decorative generated graphics:

1. Main application window
2. Entity management screen
3. Search / sorting interface
4. Example of the hierarchical data

Real screenshots are much more convincing for a portfolio than artificial diagrams.

---

# What the project demonstrates

This project brought several topics together in one application:

**Data structures**

* Trie
* Linked structures
* Hierarchical object relationships
* Indexing

**Algorithms**

* Linear Search
* Binary Search
* Bubble Sort
* Selection Sort
* Merge Sort

**Software design**

* Encapsulation
* Abstraction
* Ownership
* Separation of responsibilities
* Reusable interfaces
* Centralized consistency management

**Complexity analysis**

* Time complexity
* Input bounds
* Search tradeoffs
* Sorting costs
* Space/time tradeoffs

The main engineering problem was not writing each algorithm independently. It was deciding **where each responsibility belongs and how the structures remain consistent when one operation affects several of them.**

---

# Future work

Possible extensions include:

* Unit tests for the Trie and algorithms
* Automated invariant testing
* Performance benchmarking
* Persistent storage
* Import/export
* Prefix-based Trie search
* Database integration
* More extensive validation
* Larger-scale performance testing

---

## Author

**Amr Ahmad**

Computer Science student interested in:

`Software Engineering · Algorithms · Data Structures · Backend Development · Databases · Data Analysis · AI`

I use projects like this to strengthen the connection between theoretical computer science and practical software design.

<p align="center">

<a href="https://github.com/Amr-Ahmad-dev">
<img src="https://img.shields.io/badge/GitHub-Amr--Ahmad--dev-181717?style=for-the-badge&logo=github&logoColor=white">
</a>

<a href="https://www.linkedin.com/in/amrahmad...">
<img src="https://img.shields.io/badge/LinkedIn-Amr_Ahmad-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white">
</a>

</p>

---

<p align="center">
<sub>Java · Data Structures · Algorithms · Trie · Search · Sorting · OOP · Software Architecture</sub>
</p>
