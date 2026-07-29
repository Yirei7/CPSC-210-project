# Risk Register Application 

## My Project Description

- **What will the application do?**
My application will be a project risk register that lets a user record risks for a project, including a title, category, likelihood, and impact. The app will calculate a risk score from the factors of likelihood and impact, and let the user list, update, and close risks while displaying the highest priority ones first. Later, it will save and load the entire risk register and add a simple GUI to view and manage the risks.
- **Who will use it?**
Users of the app will primarily be those who run or contribute to projects and seek a simple way of keeping risks visible and prioritized. For instance, the user is part of a student business and wants to manage deadlines, dependencies, and scope risks. 
- **Why is this project of interest to you?**
I am interested in this project idea because I often find myself in situations, whether in solo work or team work, where I overthink what decisions to make and how to prioritize tasks. Lately, I found that writing all my university course assignments and deadlines into an excel sheet with clear labels and dates greatly helped release a lot of mental pressure. I stopped overthinking as much because I could easily scan over my excel sheet to make a logical decision about priorities and the order of completing tasks throughout the day. In this direction, I came up with my current project idea, which is similar to my homework excel sheet, except it helps record and organize risks, which would likely be a very valuable tool in real career environments.


## User Stories
- As a user, I want to be able to add multiple risks, one by one, to my risk register and specify their title, category, likelihood, and impact.
- As a user, I want to be able to view the list of risks in my risk register, including each risk's priority score and status.
- As a user, I want to be able to update a risk's likelihood and impact after it is added, so the priority score updates.
- As a user, I want to be able to close a risk when it is no longer active, so it no longer appears in the open risks list.
- As a user, I want to be able to remove multiple risks, one by one, from my risk register so they no longer appear in any source file and therefore no longer exist.
- As a user, when in the main menu, I want to be given the option to save my entire list of risks to file.
- As a user, when I start the application, I want to be given the option to load my list of risks from file.

## Instructions for End User
- You can view the panel that displays the risks that have already been added to the risk register by viewing the risk box located in the center-left of the screen.
- You can generate the first required action related to the user story "add multiple risks, one by one, to my risk register" by completing the form "Risk Details" with your desired specifications and subsequently pressing the "Add Risk" button.
- You can generate the second required action related to the user story "remove multiple risks, one by one, from my risk register" by clicking your chosen risk and then the "Remove Risk" button to remove the risk from the interface. You can perform this action repeatedly if you would like multiple risks to be temporarily removed from your risk register.
- You can located my visual component by viewing the bottom half of the window where the "Risk Matrix" is. This diagram displays how many risks in your current risk register fit under each priority score.
- You can save the state of my application by clicking the top left corner, labeled "File," then clicking "Save."
- You can reload the state of my application by clicking the top left corner, labeled "File," then clicking "Load."

## Phase 4: Task 2
Sample event log:
Thu Mar 26 11:31:15 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:31:20 PDT 2026
Risk added to risk register.
Thu Mar 26 11:31:20 PDT 2026
Risk added to risk register.
Thu Mar 26 11:31:20 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:31:37 PDT 2026
Risk added to risk register.
Thu Mar 26 11:31:37 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:31:50 PDT 2026
Updated risk ID 2 with likelihood 2 and impact 2.
Thu Mar 26 11:31:50 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:31:54 PDT 2026
Risk removed from risk register.
Thu Mar 26 11:31:54 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:31:57 PDT 2026
Closed risk ID 2.
Thu Mar 26 11:31:57 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:31:59 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:32:01 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:32:01 PDT 2026
Viewed open risks in risk register.
Thu Mar 26 11:32:21 PDT 2026
Risk added to risk register.
Thu Mar 26 11:32:21 PDT 2026
Viewed open risks in risk register.

## Phase 4: Task 3
One refactoring I would consider for my current project is extracting the persistence setup into a small persistence manager class. In the current design, both RiskApp and RiskAppGui create their own JsonReader and JsonWriter objects using the same JSON file path. This duplication works, but it means persistence-related setup is repeated across both UI classes. If I had more time, I would add a separate class used for creating and managing the reader and writer, and possibly centralizing save/load operations as well. Thus, both UI classes could then use that shared component instead of each handling setup independently.

I think this refactoring would improve this design by reducing duplication and making responsibilities clearer. Right now, the UI classes are responsible not only for user interaction, but also for some persistence configuration. Moving that setup into a dedicated class would better separate jobs and make the code easier to maintain if the storage location or persistence behaviour changes later. This would not add any new features, but it would definitely make the design more consistent.
