# Gitlet Design Document

**Name**: PhainonYU2367

## .gitlet Architecture
```
- .gitlet
|- HEAD
|- refs
|   |- branches
|         |- master
|- commits
|     |- 00
|        |- sdkfjl..
|- blobs // hashmap-like data structures
|    |- 00
|    |  |- dkfj...
|    |- 0a
|- staged // directly stores all the added files into this directory
|    |- file1.txt
|    |- file2.txt
|- remove
|    |- file0.txt
```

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

## Persistence

