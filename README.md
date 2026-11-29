# 2Player Battleship

2 player battleship that can be player on 2 seperate computers with a interactable GUI. This is personal to me because I like to program video and have used unity to program some of my own games

## The Problem

The problem is that Battleship needs a board, ships, and both players in the same place. This project is a way to play that game on two computers instead. Each player uses their own window on their own computer. One person hosts the server  that keeps the boards, checks every placement and shot, and tells each player only what they are allowed to see.

## How It Works/MVP SCOPE

This project uses one server and two clients. The server listens on port **5050**. Each client is a Swing window. The first player to connect is player 1 and they will start firing first.

The server owns the rules. It stores both boards, accepts or rejects ship placement, switches turns, marks hits and misses, and decides the winner. A client never receives the other player's ship locations. It only receives its own ships, its own shots, and short text messages.

Each connection is one line of text at a time, on its own thread. The client sends commands such as `NAME`, `PLACE`, `FIRE`, and `CHAT`. The server answers with control lines such as `SETUP`, `TURN`, and `SHOT HIT`. Each command has a diffrent purpose and gives diffrent information to the client or server. These commands are how they communicate with each other

This program uses a state machine with five server states: wait for two players, place ships, player 1's turn, player 2's turn, and game over. After game over the server clears the match and waits for the next two players. Each client also has there own state machine called client state machine that manages messages for the server and elements of the GUI. These states are: connect, wait, place ships, take turns, game over.

![System diagram](docs/diagram.png?v=2)

## Tech Stack

- **Language:** Java. The project was built with JDK 26. It needs JDK 25 or newer because the client uses an instance `main` and the server uses `java.lang.IO`.
- **Libraries:** Swing `javax.swing`for both windows. `java.net` sockets for the connection, with one thread per player. 
- **External tools:** Git and GitHub. 
- **Data storage:** None.



## Setup

Install JDK 25 or newer. This project was built with JDK 26. In a terminal, check the install:

```powershell

java -version

javac -version

```

Both commands need to show version 25 or higher. Then clone the repo and compile it. On Windows PowerShell:


Also, make sure that port 5050 is not being used as thats the port the server will use to listen for clients

```powershell


git clone https://github.com/arnabchakraborty0910/2PlayerOnlineBattleship.git

cd 2PlayerOnlineBattleship

New-Item -ItemType Directory -Force -Path out | Out-Null

$files = Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName }

javac -d out $files

```

On macOS or Linux:

```bash

git clone https://github.com/arnabchakraborty0910/2PlayerOnlineBattleship.git

cd 2PlayerOnlineBattleship

mkdir -p out

find src -name "*.java" > sources.txt

javac -d out @sources.txt

```

`javac` should finish with no errors. The class files are written to the `out` folder.

## Usage

Use three terminals, all opened inside `2PlayerOnlineBattleship`.

Terminal 1 starts the server. Leave this window open.

```powershell

java -cp out net.ServerMain

```

A window titled **Server** opens. It says **Server Active** and shows **Player 1 name:** and **Player 2 name:**.

Terminal 2 starts the first player:

```powershell

java -cp out net.ClientMain

```

Terminal 3 starts the second player with the same command:

```powershell

java -cp out net.ClientMain

```

On the first client, type:

- **Player name:** `Billy`
- **Server Address:** `localhost`
- Click **Connect**

On the second client, type:

- **Player name:** `Bob`
- **Server Address:** `localhost`
- Click **Connect**

You can also leave the Server Address blank and it will automatically connect to localhost

The server window then shows:

```text

Billy

Bob


```

Billy's Server box shows:

```text

You are Billy.

Place your ships.

You and the other player place ships at the same time. Click any of the buttons on the bottom of the screen to select a ship. Then move your cursor to the grid and press left click to place the ship. Press R to rotate the ship when you haven't placed it yet. Click a ship that is already on the board to pick it up. Clear removes all of your ships on the board. When all five ships are placed, press Ships Placed.

```

Each player places five ships on the **Ships** board, then presses **Ships Placed**. Press `R` to rotate a ship before placing it. After both players finish, Billy's Server box shows:

```text

Ships are placed. Billy shoots first.

Your turn.

On your turn, click a cell on the Attacks board to fire. A black cell is a hit. A circle is a miss. Hits on your own ships show on the Ships board. Wait for your turn before you fire. The Server box says whose turn it is.

```

Bob's Server box shows the same lines, except it says "It is Billy's turn." instead of "Your turn."

Billy clicks a cell on the **Attacks** board. A hit looks like this:

```text

Billy fired at row 3 col 4: HIT

```

A black cell is a hit. A circle is a miss. When every cell of one player's ships has been hit, the game-over screen shows:

```text

Game Over

Winner: Billy

Loser: Bob

```



## Running on two computers

Do the **Setup** steps on both computers, and compile on both. Both computers have to be on the same Wi-Fi.

**Computer A** hosts the game. In one terminal:

```powershell

java -cp out net.ServerMain

```

Find Computer A's Wi-Fi address:

```powershell

ipconfig

```

If your trying to use the wifi at purdue, it might not work as their wifi might not let computers connect to other computers. Instead, use a hotspot or your home wifi. Also, both computers have to be on the same wifi as the server

Use the **IPv4 Address** on the Wi-Fi adapter, such as `192.168.1.25`. Do not use `127.0.0.1`.

On Computer A, start one player in a second terminal:

```powershell

java -cp out net.ClientMain

```

- **Player name:** `Billy`
- **Server Address:** `localhost`
- Click **Connect**

**Computer B** only starts a client:

```powershell

java -cp out net.ClientMain

```

- **Player name:** `Bob`
- **Server Address:** `192.168.1.25`
- Click **Connect**

Use Computer A's real IPv4 address in place of `192.168.1.25`. The port is already 5050, so it is not typed in.

The server window on Computer A should list both names. Play the same way as on one computer: place all five ships, press **Ships Placed**, then take turns on the **Attacks** board.

If Computer B says it could not connect, allow Java through the firewall on Computer A, or allow inbound TCP port **5050**.

## Roadmap/Future updates

[x] Build the 10 by 10 board, ships, and coordinates

[x] Add both players and the rules for placing ships

[x] Add turns, hits, misses, and a winner

[x] Connect a client and a server over a socket

[x] Let two named players join the server

[x] Build the client window with a Ships board, an Attacks board, and a Server box

[x] Place ships from the window, including rotate, remove, and clear

[x] Show hits and misses, and add a game-over screen

[x] Play a full match from connect through a winner

[x] Add a chat box so the two players can talk during a match

[ ] Add a scoreboard that lasts across matches

[ ] Show win rate and win percentage

## Author

Arnab Chakraborty