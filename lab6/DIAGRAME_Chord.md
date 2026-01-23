# DIAGRAME ȘI VIZUALIZĂRI - Protocolul Chord

## 1. Topologia Inelului Chord

### 1.1 Vizualizare Inel cu 3 Noduri (IDs: 5, 7, 11)

```
                    Spațiu identificatori: [0, 31]
                    m = 5 → 2^5 = 32 poziții

         0/32
          ●────────────────────────────────────●31
          │                                    │
          │                                    │
       1  │                                    │  30
          │                                    │
          │                                    │
       2  │                                    │  29
          │                                    │
          │                                    │
       3  │                                    │  28
          │                                    │
          │                                    │
       4  │                                    │  27
          │                                    │
          │                                    │
       5 ████ NODE 5 ████                      │  26
          │   • ID: 5                          │
          │   • Port: 60200                    │  25
       6  │   • Successor: 7                   │
          │   • Predecessor: 11                │  24
          │                                    │
       7 ████ NODE 7 ████                      │  23
          │   • ID: 7                          │
          │   • Port: 60215                    │  22
       8  │   • Successor: 11                  │
          │   • Predecessor: 5                 │  21
          │                                    │
       9  │                                    │  20
          │                                    │
          │                                    │  19
      10  │                                    │
          │                                    │  18
          │                                    │
      11 ████ NODE 11 ████                     │  17
          │   • ID: 11                         │
          │   • Port: 60237                    │  16
      12  │   • Successor: 5                   │
          │   • Predecessor: 7                 │  15
          │                                    │
      13  │                                    │  14
          └────────────────────────────────────┘


    ┌─────────────────────────────────────────────────────┐
    │  LEGĂTURI ÎN INEL (Successor/Predecessor)           │
    ├─────────────────────────────────────────────────────┤
    │                                                     │
    │       5 ──successor──→ 7                           │
    │       ↑                 │                          │
    │       │                 │                          │
    │   predecessor      successor                       │
    │       │                 │                          │
    │       │                 ↓                          │
    │      11 ←──predecessor── 7                        │
    │       │                                            │
    │       └─────successor─────→ 5                     │
    │                                                     │
    └─────────────────────────────────────────────────────┘
```

---

## 2. Finger Table - Reprezentare Grafică

### 2.1 Node 5 - Finger Table

```
┌────────────────────────────────────────────────────────────┐
│                    FINGER TABLE - NODE 5                   │
├────────┬──────────┬───────────┬────────────┬──────────────┤
│ Index  │ Formula  │   Start   │  Interval  │  Successor   │
├────────┼──────────┼───────────┼────────────┼──────────────┤
│   1    │ 5+2^0    │     6     │  [6, 7)    │      7       │
│   │    │          │           │            │      │       │
│   │    │          │     ●─────┼────────────┼──────●       │
│   │    │          │           │            │              │
├────────┼──────────┼───────────┼────────────┼──────────────┤
│   2    │ 5+2^1    │     7     │  [7, 9)    │      7       │
│   │    │          │           │            │      │       │
│   │    │          │     ●─────┼────────────┼──────●       │
│   │    │          │           │            │              │
├────────┼──────────┼───────────┼────────────┼──────────────┤
│   3    │ 5+2^2    │     9     │  [9, 13)   │     11       │
│   │    │          │           │            │      │       │
│   │    │          │     ●─────┼────────────┼──────●       │
│   │    │          │           │            │              │
├────────┼──────────┼───────────┼────────────┼──────────────┤
│   4    │ 5+2^3    │    13     │ [13, 21)   │  5 (wrap)    │
│   │    │          │           │            │      │       │
│   │    │     wrap around      │            │      ●       │
│   │    │          │           │            │   (self)     │
├────────┼──────────┼───────────┼────────────┼──────────────┤
│   5    │ 5+2^4    │    21     │ [21, 5)    │  5 (wrap)    │
│   │    │          │           │            │      │       │
│   └────┤     wrap around      │            │      ●       │
│        │          │           │            │   (self)     │
└────────┴──────────┴───────────┴────────────┴──────────────┘

    Vizualizare pe inel:
    
         5 (self)
         │
         ├─[1]──→ 6, 7 ──→ Node 7
         │
         ├─[2]──→ 7, 8 ──→ Node 7
         │
         ├─[3]──→ 9, 10, 11, 12 ──→ Node 11
         │
         ├─[4]──→ 13-20 ──wrap──→ Node 5
         │
         └─[5]──→ 21-4 ──wrap──→ Node 5
```

### 2.2 Node 7 - Finger Table

```
┌────────────────────────────────────────────────────────────┐
│                    FINGER TABLE - NODE 7                   │
├────────┬──────────┬───────────┬────────────┬──────────────┤
│ Index  │ Formula  │   Start   │  Interval  │  Successor   │
├────────┼──────────┼───────────┼────────────┼──────────────┤
│   1    │ 7+2^0    │     8     │  [8, 9)    │     11       │
│   2    │ 7+2^1    │     9     │  [9, 11)   │     11       │
│   3    │ 7+2^2    │    11     │ [11, 15)   │     11       │
│   4    │ 7+2^3    │    15     │ [15, 23)   │  5 (wrap)    │
│   5    │ 7+2^4    │    23     │ [23, 7)    │  5 (wrap)    │
└────────┴──────────┴───────────┴────────────┴──────────────┘

    Putere de acoperire:
    
         7 (self)
         │
         ├─[1,2,3]──→ 8-14 ──→ Node 11
         │
         └─[4,5]────→ 15-6 ──wrap──→ Node 5
```

### 2.3 Node 11 - Finger Table

```
┌────────────────────────────────────────────────────────────┐
│                   FINGER TABLE - NODE 11                   │
├────────┬──────────┬───────────┬────────────┬──────────────┤
│ Index  │ Formula  │   Start   │  Interval  │  Successor   │
├────────┼──────────┼───────────┼────────────┼──────────────┤
│   1    │ 11+2^0   │    12     │ [12, 13)   │  5 (wrap)    │
│   2    │ 11+2^1   │    13     │ [13, 15)   │  5 (wrap)    │
│   3    │ 11+2^2   │    15     │ [15, 19)   │  5 (wrap)    │
│   4    │ 11+2^3   │    19     │ [19, 27)   │  5 (wrap)    │
│   5    │ 11+2^4   │    27     │ [27, 11)   │  5 (wrap)    │
└────────┴──────────┴───────────┴────────────┴──────────────┘

    Observație: Toate intrările → Node 5
    
         11 (self)
         │
         └─[1,2,3,4,5]──→ 12-10 ──wrap──→ Node 5
```

---

## 3. Flux de Căutare - Diagrame Secvențiale

### 3.1 Căutarea Cheii K=9 (start: Node 5)

```
┌────────┐              ┌────────┐              ┌────────┐
│ Node 5 │              │ Node 7 │              │ Node11 │
└───┬────┘              └───┬────┘              └───┬────┘
    │                       │                       │
    │ STEP 1: Verif local   │                       │
    │ 9 ∈ (5, 7]? NU       │                       │
    │                       │                       │
    │ STEP 2: Consult FT    │                       │
    │ Entry 3: start=9 →11  │                       │
    │ Choose: forward to 7  │                       │
    │                       │                       │
    │  LOOKUP_FWD(K=9)      │                       │
    │──────────────────────→│                       │
    │                       │                       │
    │                       │ STEP 3: Verif local   │
    │                       │ 9 ∈ (7, 11]? DA ✓    │
    │                       │ Successor = 11        │
    │                       │                       │
    │  LOOKUP_RESP(S=11)    │                       │
    │←──────────────────────│                       │
    │                       │                       │
    │ STEP 4: Forward data  │                       │
    │  STORE_DATA(K=9)      │                       │
    │───────────────────────────────────────────────→│
    │                       │                       │
    │                       │                       │ STEP 5:
    │                       │                       │ Store K=9
    │                       │                       │
    │  STORE_CONFIRM        │                       │
    │←───────────────────────────────────────────────│
    │                       │                       │
    ▼                       ▼                       ▼

    REZULTAT:
    • Cheia 9 stocată la Node 11
    • Total hop-uri: 2 (5→7, 5→11)
    • Complexitate: O(log 3) ≈ O(2)
```

### 3.2 Căutarea Cheii K=6 (start: Node 11)

```
┌────────┐              ┌────────┐              ┌────────┐
│ Node11 │              │ Node 5 │              │ Node 7 │
└───┬────┘              └───┬────┘              └───┬────┘
    │                       │                       │
    │ STEP 1: Verif local   │                       │
    │ 6 ∈ (11, 5]? NU      │                       │
    │ (6 > 5, check wrap)   │                       │
    │                       │                       │
    │ STEP 2: Consult FT    │                       │
    │ All entries → 5       │                       │
    │                       │                       │
    │  LOOKUP_FWD(K=6)      │                       │
    │──────────────────────→│                       │
    │                       │                       │
    │                       │ STEP 3: Verif local   │
    │                       │ 6 ∈ (5, 7]? DA ✓     │
    │                       │ Successor = 7         │
    │                       │                       │
    │  LOOKUP_RESP(S=7)     │                       │
    │←──────────────────────│                       │
    │                       │                       │
    │ STEP 4: Store         │                       │
    │  STORE_DATA(K=6)      │                       │
    │───────────────────────────────────────────────→│
    │                       │                       │
    │                       │                       │ STEP 5:
    │                       │                       │ Store K=6
    │                       │                       │
    │  STORE_CONFIRM        │                       │
    │←───────────────────────────────────────────────│
    │                       │                       │
    ▼                       ▼                       ▼

    REZULTAT:
    • Cheia 6 stocată la Node 7
    • Path: 11→5→7
    • Hop-uri: 2
```

---

## 4. Transfer de Fișiere - Diagrama Secvențială

```
┌─────────┐        ┌─────────┐        ┌─────────┐        ┌─────────┐
│  User   │        │ Node 5  │        │ Node 7  │        │ Node11  │
└────┬────┘        └────┬────┘        └────┬────┘        └────┬────┘
     │                  │                  │                  │
     │ 1. Store file    │                  │                  │
     │  "test.txt"      │                  │                  │
     │  ID = 9          │                  │                  │
     │─────────────────→│                  │                  │
     │                  │                  │                  │
     │                  │ 2. Lookup        │                  │
     │                  │  Successor(9)    │                  │
     │                  │──────────────────→│                  │
     │                  │                  │                  │
     │                  │                  │ 3. Check         │
     │                  │                  │  9 ∈ (7,11]? ✓  │
     │                  │                  │  Return S=11     │
     │                  │                  │                  │
     │                  │  4. Response     │                  │
     │                  │  Successor=11    │                  │
     │                  │←──────────────────│                  │
     │                  │                  │                  │
     │                  │ 5. Transfer File │                  │
     │                  │  {ID:9, name:"test.txt", data:[...]}│
     │                  │─────────────────────────────────────→│
     │                  │                  │                  │
     │                  │                  │                  │ 6. Store
     │                  │                  │                  │ locally
     │                  │                  │                  │
     │                  │  7. Confirm      │                  │
     │                  │  Success         │                  │
     │                  │←─────────────────────────────────────│
     │                  │                  │                  │
     │  8. Notification │                  │                  │
     │  "File stored"   │                  │                  │
     │←─────────────────│                  │                  │
     │                  │                  │                  │
     ▼                  ▼                  ▼                  ▼

     MESAJE:
     1. User input
     2. LOOKUP_REQUEST (Type 2)
     3. Internal verification
     4. LOOKUP_RESPONSE (Type 3)
     5. FILE_TRANSFER_REQUEST (Type 9)
     6. Local storage operation
     7. FILE_TRANSFER_RESPONSE (Type 10)
     8. User notification
```

---

## 5. Adăugarea unui Nod Nou - Diagrama Completă

```
┌──────────────┐    ┌──────────────┐    ┌──────────┐    ┌──────────┐
│ Discovery    │    │  New Node    │    │  Node 5  │    │  Node 11 │
│   Node       │    │   (ID=7)     │    │          │    │          │
└──────┬───────┘    └──────┬───────┘    └─────┬────┘    └─────┬────┘
       │                   │                   │               │
       │                   │                   │               │
       │ 1. START          │                   │               │
       │                   │                   │               │
       │  2. REGISTER_REQ  │                   │               │
       │  {id:7, ip, port} │                   │               │
       │←──────────────────│                   │               │
       │                   │                   │               │
       │ 3. Process        │                   │               │
       │  - Store node     │                   │               │
       │  - Pick random    │                   │               │
       │    existing: N5   │                   │               │
       │                   │                   │               │
       │  4. REGISTER_RESP │                   │               │
       │  {status:OK,      │                   │               │
       │   random:N5}      │                   │               │
       │──────────────────→│                   │               │
       │                   │                   │               │
       │                   │ 5. LOOKUP_REQ     │               │
       │                   │  Find succ(7)     │               │
       │                   │──────────────────→│               │
       │                   │                   │               │
       │                   │                   │ 6. Calc       │
       │                   │                   │  7 ∈ (5,11]  │
       │                   │                   │  Succ = 11    │
       │                   │                   │               │
       │                   │  7. LOOKUP_RESP   │               │
       │                   │  {successor:11}   │               │
       │                   │←──────────────────│               │
       │                   │                   │               │
       │                   │ 8. Update own FT  │               │
       │                   │  - Successor: 11  │               │
       │                   │  - Pred: ask 11   │               │
       │                   │                   │               │
       │                   │ 9. ASK_PRED_REQ   │               │
       │                   │───────────────────────────────────→│
       │                   │                   │               │
       │                   │                   │               │ 10. Check
       │                   │                   │               │ Pred=5
       │                   │                   │               │
       │                   │  11. ASK_PRED_RESP│               │
       │                   │  {predecessor:5}  │               │
       │                   │←───────────────────────────────────│
       │                   │                   │               │
       │                   │ 12. Notify nodes  │               │
       │                   │  UPDATE_FT        │               │
       │                   │──────────────────→│               │
       │                   │──────────────────────────────────→│
       │                   │                   │               │
       │                   │                   │ 13. Update    │
       │                   │                   │  - Succ: 7    │
       │                   │                   │  - Update FT  │
       │                   │                   │               │
       │                   │                   │               │ 14. Update
       │                   │                   │               │  - Pred: 7
       │                   │                   │               │  - Upd FT
       │                   │                   │               │
       │                   │ 15. STABILIZED    │               │
       │                   │  ✓ Ring: 5→7→11→5 │               │
       │                   │                   │               │
       ▼                   ▼                   ▼               ▼

STARE FINALĂ:
┌────────────────────────────────────────────────────────┐
│  Inel: 5 ↔ 7 ↔ 11 ↔ 5                                │
│                                                        │
│  Node 5:  Succ=7,  Pred=11,  FT updated               │
│  Node 7:  Succ=11, Pred=5,   FT complete              │
│  Node 11: Succ=5,  Pred=7,   FT updated               │
└────────────────────────────────────────────────────────┘
```

---

## 6. Distribuția Responsabilităților

```
┌─────────────────────────────────────────────────────────────┐
│           DISTRIBUȚIA CHEILOR ÎN SPAȚIUL [0, 31]            │
└─────────────────────────────────────────────────────────────┘

  Cheie    Responsabil    Explicație
  ─────    ───────────    ──────────────────────────────────
    0         Node 5      Succesor(0) = primul nod ≥ 0 = 5
    1         Node 5      1 ∈ (11, 5]
    2         Node 5      2 ∈ (11, 5]
    3         Node 5      3 ∈ (11, 5]
    4         Node 5      4 ∈ (11, 5]
    5         Node 5      5 = Node 5 (exact match)
  ═════    ═══════════
    6         Node 7      6 ∈ (5, 7]
    7         Node 7      7 = Node 7 (exact match)
  ═════    ═══════════
    8         Node 11     8 ∈ (7, 11]
    9         Node 11     9 ∈ (7, 11]
   10         Node 11     10 ∈ (7, 11]
   11         Node 11     11 = Node 11 (exact match)
  ═════    ═══════════
   12         Node 5      Wrap: 12 ∈ (11, 5] (circular)
   13         Node 5      13 ∈ (11, 5]
   ...        ...         ...
   30         Node 5      30 ∈ (11, 5]
   31         Node 5      31 ∈ (11, 5]

┌──────────────────────────────────────────────────┐
│  STATISTICI LOAD BALANCING                       │
├──────────────────────────────────────────────────┤
│                                                  │
│  Node 5:  26 chei (0-5, 12-31)  →  81.25%      │
│  Node 7:   2 chei (6-7)          →   6.25%      │
│  Node 11:  4 chei (8-11)         →  12.50%      │
│                                                  │
│  TOTAL:   32 chei                →  100.00%     │
│                                                  │
│  Observație: Distribuție neuniformă datorită     │
│  numărului mic de noduri. Cu N mare → uniform   │
└──────────────────────────────────────────────────┘
```

---

## 7. Complexitate și Performance

### 7.1 Complexitate Operații

```
┌─────────────────────────────────────────────────────────┐
│                    COMPLEXITĂȚI                         │
├─────────────────┬───────────────┬───────────────────────┤
│   Operație      │  Complexitate │  Explicație           │
├─────────────────┼───────────────┼───────────────────────┤
│ Lookup          │   O(log N)    │ Finger table jumps    │
│ Insert node     │   O(log² N)   │ Lookup + FT updates   │
│ Delete node     │   O(log² N)   │ Similar cu insert     │
│ Space per node  │   O(log N)    │ Finger table size=m   │
│ Stabilize       │   O(log² N)   │ Periodic maintenance  │
└─────────────────┴───────────────┴───────────────────────┘
```

### 7.2 Analiza Hop-urilor

```
┌──────────────────────────────────────────────────────────┐
│         NUMĂR DE HOP-URI ÎN FUNCȚIE DE N                 │
├──────────┬──────────┬──────────────┬────────────────────┤
│ N noduri │  m bits  │  Max hops    │  Avg hops          │
├──────────┼──────────┼──────────────┼────────────────────┤
│    3     │    5     │      2       │     1-2            │
│    8     │    3     │      3       │     1-2            │
│   32     │    5     │      5       │     2-3            │
│  128     │    7     │      7       │     3-4            │
│ 1024     │   10     │     10       │     4-6            │
│ 4096     │   12     │     12       │     5-7            │
└──────────┴──────────┴──────────────┴────────────────────┘

Grafic (aproximativ pentru vizualizare):

Hop-uri
   12 │                                      ●
      │                                  ●
   10 │                              ●
      │                          ●
    8 │                      ●
      │                  ●
    6 │              ●
      │          ●
    4 │      ●
      │  ●
    2 │●
      │
    0 └─────┬─────┬─────┬─────┬─────┬────→ N noduri
          3    32   128  512  2048  8192
```

---

## 8. Scenarii de Eroare și Recovery

### 8.1 Node Failure

```
SCENARIU: Nodul 7 pică (fail)

ÎNAINTE:                      DUPĂ DETECTARE:
    5 → 7 → 11 → 5                5 → 11 → 5
        ↓                             ↓
      FAILED                     7 eliminated

PROCES RECOVERY:
1. Node 5 detectează timeout la comunicarea cu 7
2. Node 5 verifică successor list (dacă există)
3. Node 5 își actualizează successor la 11
4. Node 11 își actualizează predecessor la 5
5. Node 5 trimite UPDATE_FT la noduri relevante
6. Sistemul stabilizat fără Node 7

MESAJE PIERDUTE:
• Lookup requests către 7 → timeout → retry
• Files stored la 7 → pierdute (fără replicare)

SOLUȚIE: Successor lists + replicare
```

### 8.2 Network Partition

```
SCENARIU: Partiție de rețea separă sistemul

ÎNAINTE:              DUPĂ PARTIȚIE:
 5 → 7 → 11 → 5       Partition A: 5 → 5
                      Partition B: 7 → 11 → 7

CONSECINȚE:
• Două inele separate
• Posibile chei duplicate
• Inconsistențe la reunificare

RECOVERY:
• Detectare prin stabilizare
• Reconciliere vector clocks
• Merge conflict resolution
```

---

## 9. Optimizări Posibile

### 9.1 Successor Lists

```
FĂRĂ Successor List:      CU Successor List (k=3):
  Node 5:                   Node 5:
  ├─ Successor: 7           ├─ Successors: [7, 11, 5]
  └─ FT: [...]              ├─ Primary: 7
                            ├─ Backup1: 11
                            ├─ Backup2: 5
                            └─ FT: [...]

Avantaj: Fault tolerance - dacă 7 pică, imediat switch la 11
```

### 9.2 Proximity-Based Routing

```
CLASIC:                   PROXIMITY-AWARE:
Choose by ID distance     Choose by network latency

Example:
Lookup(9) from Node5      Lookup(9) from Node5
├─ Option A: → 7 (US)     ├─ Latency to 7: 200ms
└─ Option B: → 11 (EU)    └─ Latency to 11: 50ms
                          
Choice: 7 (by FT)         Choice: 11 (by latency)
```

---

## 10. Comparație cu Alte DHT-uri

```
┌─────────────┬──────────┬──────────┬──────────┬───────────┐
│  Protocol   │  Lookup  │  State   │ Network  │  Fault    │
│             │  Time    │  per     │  Traffic │ Tolerance │
│             │          │  Node    │          │           │
├─────────────┼──────────┼──────────┼──────────┼───────────┤
│ Chord       │ O(log N) │ O(log N) │  Medium  │   Good    │
│ Pastry      │ O(log N) │ O(log N) │  Medium  │   Good    │
│ Tapestry    │ O(log N) │ O(log N) │  High    │   Better  │
│ CAN         │ O(N^1/d) │ O(d)     │  Low     │   Fair    │
│ Kademlia    │ O(log N) │ O(log N) │  Low     │   Best    │
└─────────────┴──────────┴──────────┴──────────┴───────────┘

Chord: Simplitate + eficiență
Kademlia: Fault tolerance superior (folosit în BitTorrent)
CAN: Low state, dar lookup mai lent
```

---

**Acest document vizualizează conceptele fundamentale ale protocolului Chord pentru înțelegere intuitivă și completă.**
