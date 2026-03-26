# Structure Class Diagram (Database Usage)

**Issue:** #26

---

## Description

This structure class diagram defines database accession for the game platform. It shows all services that use the database and which functions the database is used for. 

---

### Outstanding Issues:

* How are players authenticated if player accounts are not persistent (cannot verify if an account has already been created, players have to keep creating a new account??) -> solution: set up automatic file loading on initialization. If file load unsuccessful, matchmaking and player profile updating becomes unavailable (players can play without logging in, for no stakes?)
* Why does platform core>Leaderboard store the game result? -> this would be a separate database. I would merge log game result with computing player profile stats 
  * We don’t do anything with the game result aside from computing player stats. Unless, for each game you wanted to show who won the last few games etc.
