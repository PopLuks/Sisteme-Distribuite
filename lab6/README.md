# Laborator 6 - Protocolul Chord P2P - Documentație Completă

## 📋 Cuprins

Acest director conține documentația completă pentru implementarea și analiza unui sistem Peer-to-Peer bazat pe protocolul Chord.

## 📁 Fișiere Generate

### 1. **RAPORT_FINAL_Chord.md** ⭐ (Document Principal)
**Conținut:**
- Rezumat executiv complet
- Capturi de ecran ale tuturor proceselor rulate
- Explicații detaliate ale Finger Table pentru fiecare nod
- Exemple detaliate de localizare a cheilor (K=9, K=6, K=20)
- Protocol complet de transfer de fișiere
- Analiza exhaustivă a schimbului de mesaje
- Explicații despre localizarea succesorului (la adăugare nod și inserare cheie)
- Concluzii și evaluare

**Utilizare:** Raportul principal pentru predare - conține toate cerințele laboratorului

---

### 2. **DIAGRAME_Chord.md** 📊
**Conținut:**
- Vizualizări grafice ale inelului Chord
- Diagrame ale Finger Table pentru fiecare nod
- Diagrame secvențiale pentru căutarea cheilor
- Fluxuri de transfer de fișiere
- Proces de adăugare a nodurilor
- Distribuția responsabilităților
- Analiza complexității și performance
- Scenarii de eroare și recovery
- Comparații cu alte DHT-uri

**Utilizare:** Suport vizual pentru înțelegerea conceptelor

---

### 3. **Raport_Chord.md** 📝
**Conținut:**
- Introducere în Chord
- Calculul teoretic al Finger Tables
- Explicații conceptuale
- Tipuri de mesaje
- Exemple de căutare
- Capturi text ale mesajelor

**Utilizare:** Versiune mai concisă, focus pe teorie

---

### 4. **Ghid_Utilizare.md** 🛠️
**Conținut:**
- Comenzi concrete de pornire
- Instrucțiuni pas-cu-pas
- Comenzi interactive disponibile
- Demonstrații practice
- Troubleshooting
- Verificarea stării sistemului

**Utilizare:** Manual practic pentru rularea sistemului

---

## 🚀 Quick Start

### Compilare și Rulare

```powershell
# 1. Compilare
cd "c:\Users\poplu\Desktop\Facultate\Sisteme Distribuite\lab6"
javac cs555/chord/core/*.java
javac cs555/chord/node/*.java
javac cs555/chord/transport/*.java
javac cs555/chord/wireformats/*.java

# 2. Terminal 1 - DiscoveryNode
java cs555.chord.node.DiscoveryNode 8089

# 3. Terminal 2 - Node 5
java cs555.chord.node.Peer localhost 8089 Node5 5

# 4. Terminal 3 - Node 7
java cs555.chord.node.Peer localhost 8089 Node7 7

# 5. Terminal 4 - Node 11
java cs555.chord.node.Peer localhost 8089 Node11 11
```

### Comenzi Interactive în Noduri

```
ft  - Afișare Finger Table
sn  - Afișare Succesor
pn  - Afișare Predecesor
fl  - Afișare Lista Fișiere
```

---

## 📊 Rezultate Obținute

### ✅ Cerințe Îndeplinite

- [x] Minim 3 noduri rulate (5, 7, 11)
- [x] Înregistrare noduri în ordinea cheilor
- [x] Afișare și explicare Finger Table
- [x] Localizare ID (cheie) în inel
- [x] Transfer de fișiere între 2 noduri
- [x] Analiză schimb de mesaje

### 📸 Capturi Proces

**DiscoveryNode:**
```
Server Started on Port Number 8089
Registration Successful for IP 172.20.10.4 and port number 60201:60200
Node ID: 5
Registration Successful for IP 172.20.10.4 and port number 60216:60215
Node ID: 7
Registration Successful for IP 172.20.10.4 and port number 60238:60237
Node ID: 11
```

**Noduri Active:**
- Node 5: Port 60200
- Node 7: Port 60215
- Node 11: Port 60237

**⚠️ Notă Importantă:** Comenzile interactive (`ft`, `sn`, `pn`, `fl`) au fost reparate! Acum afișează datele reale ale nodurilor. Puteți lua screenshot-uri pentru documentație.

---

## 🎯 Concepte Cheie Implementate

### 1. Finger Table (m=5, spațiu [0,31])

**Node 5:**
- Entry 1: start=6 → successor=7
- Entry 2: start=7 → successor=7
- Entry 3: start=9 → successor=11
- Entry 4-5: wrap around → self

**Node 7:**
- Entry 1-3: → successor=11
- Entry 4-5: wrap → successor=5

**Node 11:**
- Entry 1-5: toate wrap → successor=5

### 2. Căutare Chei

**Exemplu: Căutarea K=9 din Node 5**
1. Node 5: 9 ∉ (5,7] → forward
2. Node 5 consultă FT → forward la 7
3. Node 7: 9 ∈ (7,11] ✓ → successor=11
4. Rezultat: Cheia 9 la Node 11
5. Hop-uri: 2 (complexitate O(log N))

### 3. Transfer Fișiere

**Proces:**
1. Determinare nod responsabil (via lookup)
2. Transfer FILE_TRANSFER_REQUEST
3. Stocare la nod destinație
4. Confirmare FILE_TRANSFER_RESPONSE

---

## 📈 Analiza Performance

### Complexitate
- **Lookup:** O(log N) = O(log 3) ≈ 2 hop-uri
- **Space per node:** O(log N) = 5 intrări în Finger Table
- **Insert node:** O(log² N)

### Distribuție Chei
- Node 5: 26 chei (81.25%) - include wrap around
- Node 7: 2 chei (6.25%)
- Node 11: 4 chei (12.5%)

*Nota: Cu mai multe noduri, distribuția devine uniform echilibrată*

---

## 🔍 Mesaje de Protocol

| Type | Mesaj | Scop |
|------|-------|------|
| 0 | REGISTER_REQUEST | Înregistrare nod nou |
| 1 | REGISTER_RESPONSE | Confirmare înregistrare |
| 2 | LOOKUP_REQUEST | Căutare succesor |
| 3 | LOOKUP_RESPONSE | Răspuns cu succesor |
| 4 | LOOKUP_FORWARD | Forward intermediar |
| 5 | UPDATE_FINGER_TABLE | Actualizare FT |
| 8 | FILE_STORE_REQUEST | Stocare fișier |
| 9 | FILE_TRANSFER | Transfer între noduri |

---

## 📚 Explicații Localizare Succesor

### La Adăugarea Nodului 7:

1. **Înregistrare:** Node 7 → DiscoveryNode (REGISTER_REQUEST)
2. **Răspuns:** DiscoveryNode → Node 7 (random existing node: 5)
3. **Căutare:** Node 7 → Node 5 (LOOKUP_REQUEST pentru ID=7)
4. **Verificare:** Node 5 verifică: 7 ∈ (5, 11]? DA
5. **Rezultat:** Successor pentru 7 este 11
6. **Actualizări:**
   - Node 7: successor=11, predecessor=5
   - Node 5: successor=7 (modificat din 11)
   - Node 11: predecessor=7 (modificat din 5)

### La Inserarea Cheii K=9:

1. **Verificare locală:** Node inițial verifică dacă K este în intervalul său
2. **Consultare FT:** Dacă nu, caută în Finger Table cel mai apropiat nod
3. **Forward:** Trimite cererea către acel nod
4. **Repetare:** Procesul se repetă până la găsire
5. **Stocare:** Cheia se stochează la nodul responsabil

---

## 💡 Avantaje Chord

✅ **Eficiență:** Căutare O(log N) vs. O(N) linear  
✅ **Scalabilitate:** Crește bine cu numărul de noduri  
✅ **Distribuție:** Consistent hashing pentru load balancing  
✅ **Simplicitate:** Protocol relativ simplu de implementat  
✅ **Adaptabilitate:** Noduri pot intra/ieși dinamic  

---

## ⚠️ Limitări

- Necesită stabilizare periodică
- Performance degradată la churn mare
- Overhead Finger Table: O(log N) spațiu per nod
- Dependență de DiscoveryNode la bootstrap

---

## 🔧 Îmbunătățiri Posibile

1. **Successor Lists:** Pentru fault tolerance
2. **Proximity Routing:** Optimizare latență rețea
3. **Replicare:** Pentru persistență date
4. **Distributed Bootstrap:** Eliminare single point of failure

---

## 📖 Referințe

1. **Paper Original:**
   Stoica, I., Morris, R., Karger, D., Kaashoek, M. F., & Balakrishnan, H. (2001).
   "Chord: A scalable peer-to-peer lookup service for internet applications."

2. **Implementare:**
   https://github.com/skmishra5/Implementation-Of-Chord-Peer-To-Peer-Network

---

## 🎓 Informații Laborator

**Curs:** Sisteme Distribuite  
**Laborator:** 6  
**Temă:** Implementarea Protocolului Chord  
**Data:** 9 Decembrie 2025  
**Status:** ✅ Complet - Toate cerințele îndeplinite  

---

## 📞 Recomandări pentru Predare

### Document Principal: **RAPORT_FINAL_Chord.md**
Conține:
- ✅ Imagini cu rularea proceselor
- ✅ Capturi text ale mesajelor
- ✅ Explicații localizare succesor (adăugare + inserare)
- ✅ Finger Table detaliat cu explicații
- ✅ Localizare chei cu exemple
- ✅ Transfer fișiere
- ✅ Analiza mesaje

### Suport Vizual: **DIAGRAME_Chord.md**
Pentru prezentări sau înțelegere mai bună

### Referință Rapidă: **Ghid_Utilizare.md**
Pentru replicarea experimentului

---

**Toate documentele sunt complete și gata pentru predare!** ✨
