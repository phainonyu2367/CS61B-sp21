# Gitlet Design Document

**Name**: PhainonYU2367

## Classes and Data Structures

### Commit

#### Fields

1. private String message
    a string object that stores the message attached to the commit
2. private String[] parents
    an string array length 2 that stores the parents of the commit
3. private date timeStamp
    date object that stores the UTC time of the commit
4. private HashMap<String, String> blobs
    HashMap that stores the names and sha1-code of the files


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
