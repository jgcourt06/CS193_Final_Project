# CS193_Final_Project
This is my final project for the CS193 course, which acts as a journal for stargazing sessions and their results.

The problem: It can be hard to remember your results from previous stargazing sessions, and to know what equipment to use in future sessions. So, the purpose of this program is to act as a log for the data on the stargazing sessions to help
calculate what equipment, dates, or times will be best for maximizing future results.

High-level description: This program acts as a journal and a predictor for stargazing sessions. The program starts by asking you if you 1) want to enter a new entry into the journal, or 2) get an equipment prediction on a new session. If you choose 1, it stores results right after your stargazing session, so you never have to remember them because they're all right there. It runs mainly on a PrintWriter and BufferedReader that connect to a .txt file called Journal.txt. It asks the user for the cloud cover on their session, the primary piece of equipment they used, what they were looking for (the only options are stars, constellations, and shooting stars), and if they deem the session to be successful or not. This allows for future bias when calculating the equipment, so the desired results it calculates are catered to the user's tastes, not just the raw facts you can find online. This can allow for a more satisfiable result for the client. The program stores the 20 most recent journal entries, and if the user tries to enter something when there is already 20 or more, it removes the oldest entries until it gets to 20 entries. The program checks all inputs by the user to ensure they are valid, such as blank inputs or negative numbers. If you chose 2, it reads in the info on previous stargazing sessions, asks the user for what their new goals are for this new session, the cloud cover for their new session, and uses ArrayLists to keep track of how many times total a certain piece of equipment was used, and a separate ArrayList to note how many times that piece of equipment was deemed successful for the specific thing the user is looking to find in the night sky after it was used. It then ranks the pieces of equipment based on their success rates in previous sessions, and prints them in that ranking to a file called equipmentRanking.txt. After all that, it checks that the cloud cover the user entered is low enough for what the user wishes to see, and aborts if it's too high of a cloud cover. If it isn't, then it prints out the top 3 choices for equipment to use to maximize results of the new stargazing session.

![flowchart](https://github.com/user-attachments/assets/6708d133-f9c1-45d3-b915-7fa5b44f76fa)
![SystemDiagram](https://github.com/user-attachments/assets/48f5128b-7aa9-42c1-88be-94746e31d101)


Tech stack: Java, BufferedReader, PrintWriter, FileReader, Math class, data stored in txt file, ArrayLists, FileOutputStream, File

Step by step for cloning
1. Make sure you have Git and Java installed, with JDK version 25 or newer.
2. Copy the repo URL, and go to a fresh terminal and run:
   git clone https://github.com/jgcourt06/CS193_Final_Project.git
   cd CS193_Final_Project
3. In the terminal run
   java -version
   javac -version
   and verify that both version show JDK of 25 or higher.
4. Now, run
   cd src
   Now set up Journal.txt with your preferred stargazing session stats. Make sure to save Journal.txt in src. Open a new .txt file in an app such as Notepad, and enter the data in the following specific order, each separated by commas with no spaces on either side. One entry is one line. The java program will not allow more than 20 entries, and will cut down the entries closest to the top of the file until there is only 20 entries. The order to type the data is:
   The percent cloud coverage, as a whole number without the percent sign. The name of the primary piece of equipment used in the stargazing session. What you were primarily looking for in the session, only put either stars, constellations, or shooting stars. And finally, just a yes or no on if you believed the stargazing session was successful or not.
    If you do not want to type out your own Journal file, here is a sample starting entry to put into your file. MAKE SURE that the file name is Journal.txt
   40,telescope,stars,yes
   80,map,constellations,no
   38,binoculars,stars,no
   5,nothing,shooting stars,yes
   15,telescope,constellations,no
   20,binoculars,shooting stars,no
5. Compile and run the program by running
   javac Main.java
   java Main
   

- [x] Setup git repo and environment
- [x] Use BufferedReader and PrintWriter to create 'Journal.txt' file, ask user for stargazing session info, and write it into the journal file
- [x] Write BufferedReader to analyze data and calculate what equipment has been most successful using math class, ranking all used equipment based on success rate, and print it into 'equipmentRanking.txt'
- [x] Read input on users desired goals for next stargazing session and analyze if that goal was in any past results and how it’s success rate was, and what equipment was used
- [x] Calculate what conditions and equipment would be best for users desired goals and print it to the user

Video walkthrough link: https://www.youtube.com/watch?v=JzmWQC5QcdU
