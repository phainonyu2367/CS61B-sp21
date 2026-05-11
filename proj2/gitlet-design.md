# Gitlet Design Document

**Name**: PhainonYU2367

## Classes and Data Structures

### Commit

#### Fields

1. private final String message
    a string object that stores the message attached to the commit
2. private final ArrayLists<String> parents
    a string array length 2 that stores the parents of the commit
3. private final Date date
    date object that stores the UTC time of the commit
4. private final TreeMap<String, String> blobs
    TreeMap that stores the names and sha1-code of the files

#### Data Structure
The idea of choosing arraylists to store the sha1 code string of the parents is quite simple, since we only have at most
two parents, and we won't modify it in the future, choosing an ArrayList is the simplest way to do so.

However, choosing TreeMap to store the blobs' names and there sha1 codes is a reluctant choice. Most of the cases when we
need to visit the blobs, we simply need to check whether a file exists in the blobs or not. However, to form unique sha1
id for the commit and makes sure it is the same every time requires us to ensure the sequence of the codes we visit 
everytime remains the same, however, hashmap couldn't achieve this effect. This is a natural feature for TreeMaps but not
hashmaps, so we choose TreeMaps here.

### Repository

#### Fields

1. Repository files architecture listed above, TL, will not extend here
2. 


## Algorithms

### init

### add

### commit

### status

### log

### global_log

### branch

### checkout

### rm

### rm-branch

### find

### reset

### merge 

## Persistence

### Directory Structure
```
.gitlet
 | - staging_area
 |       |- wug.txt
 |       |- notwug.txt
 | - commits
 |       | - 00
 |            |- a291kdf
 | - blobs
 |     | - 00
 |          |- dskfj019
 | - remove
 |      | - wug2.txt
 | - HEAD
 | - refs
 |    | - master
```

### Commit
The commit class will only handle the logic of the information formatting or identification of the commits, but will not
cover any logic for the store 

