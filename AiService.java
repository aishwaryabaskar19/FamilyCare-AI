package com.familyai.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class AiService {

  // Simple in-memory storage for demonstration of "Context-Aware" persistence
  private final java.util.List<String> familyMembers = new java.util.ArrayList<>(
      java.util.Arrays.asList("Mom", "Dad", "Grandma", "Grandpa", "Alice (Daughter)", "Bella (Daughter)",
          "John (Staff)", "Mary (Staff)"));
  private final java.util.List<String> routineList = new java.util.ArrayList<>();
  private final java.util.List<String> shoppingList = new java.util.ArrayList<>();

  // NEW: Family Sync & Assignment Map
  private final java.util.Map<String, String> memberCodes = new java.util.HashMap<>() {
    {
      put("mom", "MOM-001");
      put("dad", "DAD-777");
      put("grandma", "GRN-101");
      put("grandpa", "GRP-202");
      put("alice", "KID-001");
      put("bella", "KID-002");
      put("john", "STF-100");
      put("mary", "STF-101");
    }
  };

  // NEW: Real-Time Contact Details (Edit these to personalize!)
  private final java.util.Map<String, String> familyPhones = new java.util.HashMap<>() {
    {
      put("mom", "+1-555-0101");
      put("dad", "+1-555-0102");
      put("john", "+1-555-0200"); // Staff
    }
  };

  private final java.util.Map<String, java.util.List<String>> memberTasks = new java.util.HashMap<>();

  // NEW: Persona & Insight State
  private String currentPersona = "Standard"; // Standard, Mom, Kid, Elder
  private String currentUser = "Guest";

  public AiService() {
    // SEED DAILY TASKS
    memberTasks.computeIfAbsent("mom", k -> new java.util.ArrayList<>())
        .addAll(java.util.Arrays.asList("Plan Family Dinner", "Verify School Forms"));
    memberTasks.computeIfAbsent("dad", k -> new java.util.ArrayList<>())
        .addAll(java.util.Arrays.asList("Check Home Security", "Car Maintenance"));
    memberTasks.computeIfAbsent("alice", k -> new java.util.ArrayList<>())
        .addAll(java.util.Arrays.asList("30min Piano Practice", "Math Homework"));
    memberTasks.computeIfAbsent("bella", k -> new java.util.ArrayList<>())
        .addAll(java.util.Arrays.asList("Pack School Bag", "Water Plants"));
    memberTasks.computeIfAbsent("grandma", k -> new java.util.ArrayList<>())
        .addAll(java.util.Arrays.asList("Morning Walk", "Read 3 Chapters"));
    memberTasks.computeIfAbsent("grandpa", k -> new java.util.ArrayList<>())
        .addAll(java.util.Arrays.asList("Check BP Lounge", "Organize Tools"));
  }

  public String processMessage(String input) {
    if (input == null)
      return "I didn't catch that.";
    String lowerInput = input.trim().toLowerCase();

    // Intent: DIAGNOSTICS (Quiet)
    if (lowerInput.equals("get_diag")) {
      return "DEBUG_LEVEL: High\n" +
          "Persona: " + currentPersona + "\n" +
          "Connected: " + currentUser + "\n" +
          "Memory_State: " + familyMembers.size() + " active contexts.";
    }

    // Intent: INSIGHTS (Quiet)
    if (lowerInput.equals("get_insights")) {
      String[] insights = {
          "💡 **Proactive Insight**: Alice has Piano Class at 4 PM. John (Staff) is nearby; shall I notify him for pickup?",
          "🌡️ **Smart Home**: House is empty but HVAC is at 22°C. Eco-Mode recommended.",
          "💊 **Health**: Grandpa haven't logged his evening meds. Sending gentle reminder."
      };
      return insights[(int) (Math.random() * insights.length)];
    }

    // --- 1. FAMILY SYNC & CONNECTION (New Feature) ---

    // Intent: SHOW CODES
    if (lowerInput.contains("family code") || lowerInput.contains("connect app")
        || lowerInput.contains("sync device")) {
      return "🔗 **Family Connection Hub**\n\n" +
          "🏠 **Family ID**: FAM-2025-SECURE\n" +
          "--------------------------------\n" +
          "👤 **Mom**: MOM-001 | 👤 **Dad**: DAD-777\n" +
          "👵 **Grandma**: GRN-101 | 👴 **Grandpa**: GRP-202\n" +
          "👧 **Alice**: KID-001 | 👧 **Bella**: KID-002\n" +
          "🛠️ **John**: STF-100 | 🛠️ **Mary**: STF-101\n\n" +
          "Enter these codes on other devices to sync!";
    }

    // Intent: VERIFY SYNC CODE (New Feature)
    if (lowerInput.startsWith("sync code:")) {
      String code = input.replace("Sync Code:", "").trim();
      // Reverse lookup to find name
      String foundMember = null;
      for (java.util.Map.Entry<String, String> entry : memberCodes.entrySet()) {
        if (entry.getValue().equalsIgnoreCase(code)) {
          foundMember = entry.getKey();
          break;
        }
      }

      if (foundMember != null) {
        this.currentUser = foundMember.substring(0, 1).toUpperCase() + foundMember.substring(1);
        if (foundMember.equals("mom") || foundMember.equals("dad"))
          currentPersona = "Mom";
        else if (foundMember.equals("alice") || foundMember.equals("bella"))
          currentPersona = "Kid";
        else if (foundMember.equals("grandma") || foundMember.equals("grandpa"))
          currentPersona = "Elder";
        else
          currentPersona = "Standard";

        String role = "Member";
        if (foundMember.equals("mom") || foundMember.equals("dad"))
          role = "Admin 🛡️";
        if (foundMember.equals("john") || foundMember.equals("mary"))
          role = "Staff 🛠️";

        return "✅ **Identity Verified**\n" +
            "Welcome back, **" + foundMember.substring(0, 1).toUpperCase() + foundMember.substring(1) + "**!\n" +
            "📱 **Device Status**: Connected\n" +
            "🔑 **Role**: " + role + "\n" +
            "System Persona switched to: **" + currentPersona + " Mode**.\n" +
            "You can now manage tasks and receive alerts.";
      } else {
        return "❌ **Connection Failed**: Invalid Code '" + code + "'. Please try again.";
      }
    }

    // Intent: ASSIGN TASK
    if (lowerInput.startsWith("assign") || lowerInput.contains("give task")) {
      // Simple parsing: "Assign [Task] to [Name]"
      String target = null;
      String task = null;

      if (lowerInput.contains(" to ")) {
        String[] parts = input.split(" to ");
        task = parts[0].replace("assign", "").replace("give task", "").trim();
        target = parts[1].trim().toLowerCase().replace(".", "");
      }

      // Flexible matching for new members
      String finalTarget = target;
      if (target != null) {
        boolean exists = familyMembers.stream().map(String::toLowerCase).anyMatch(m -> m.contains(finalTarget));
        if (exists) {
          // Try to resolve code
          String key = memberCodes.keySet().stream().filter(k -> finalTarget.contains(k)).findFirst().orElse("UNK-000");
          String code = memberCodes.getOrDefault(key, "FAM-MEM");

          memberTasks.computeIfAbsent(finalTarget, k -> new java.util.ArrayList<>()).add(task);
          return "✅ **Task Assigned**: '" + task + "'\n" +
              "👤 **To**: " + finalTarget + " (" + code + ")\n" +
              "📲 **Alert**: Sent to " + finalTarget + "'s Device 🔔";
        }
      }
      return "❓ Use format: 'Assign [Task] to [Name]'. Example: 'Assign Clean room to Alice'.";
    }

    // Intent: CHECK PERSONAL TASKS
    if (lowerInput.contains("my tasks") || lowerInput.contains("what do i have")) {
      // Simulate acting as "Mom" for demo default, or check if name mentioned
      String user = "mom";
      for (String key : memberCodes.keySet()) {
        if (lowerInput.contains(key))
          user = key;
      }

      java.util.List<String> tasks = memberTasks.getOrDefault(user, new java.util.ArrayList<>());
      if (tasks.isEmpty())
        return "📂 **" + user.toUpperCase() + "'s Tasks**: No pending tasks.";
      return "📋 **" + user.toUpperCase() + "'s Assignments**:\n- " + String.join("\n- ", tasks);
    }

    // --- 2. EXISTING ACTIONABLE AI LOGIC ---

    // Intent: SHOPPING LIST (New Feature)
    if (lowerInput.contains("add to list") || lowerInput.contains("buy") || lowerInput.contains("shopping")) {
      if (lowerInput.contains("show") || lowerInput.contains("what")) {
        if (shoppingList.isEmpty())
          return "🛒 **Shopping List**: Empty. Tell me 'Buy milk' to add items.";
        return "🛒 **Family Shopping List**:\n- " + String.join("\n- ", shoppingList);
      }
      // Extract item (simple heuristic)
      String item = input.replace("add to list", "").replace("buy", "").replace("shopping", "").replace("add", "")
          .trim();
      if (!item.isEmpty()) {
        shoppingList.add(item);
        return "✅ **Updated List**: Added '" + item + "' to the grocery list.";
      }
    }

    // Intent: SMART HOME (New Feature)
    if (lowerInput.contains("turn on") || lowerInput.contains("turn off") || lowerInput.contains("lights")) {
      return "🏠 **Smart Home**: Living Room Lights set to **" + (lowerInput.contains("on") ? "ON 💡" : "OFF 🌑")
          + "**.";
    }
    if (lowerInput.contains("set temp") || lowerInput.contains("thermostat")) {
      return "🌡️ **Climate Control**: House temperature set to **22°C** (Eco Mode).";
    }

    // Intent: FAMILY LOCATION (Context Awareness)
    if (lowerInput.contains("where is") || lowerInput.contains("locate")) {
      if (lowerInput.contains("dad"))
        return "📍 **Dad**: At Work (Downtown). Battery: 85%.";
      if (lowerInput.contains("mom"))
        return "📍 **Mom**: Home (Garden). Battery: 92%.";
      if (lowerInput.contains("alice"))
        return "📍 **Alice**: School (Piano Class). Battery: 60%.";
      if (lowerInput.contains("bella"))
        return "📍 **Bella**: Playground. Battery: 75%.";
      if (lowerInput.contains("grandma"))
        return "📍 **Grandma**: Bedroom (Resting). Battery: 98%.";
      if (lowerInput.contains("john"))
        return "📍 **John (Staff)**: Grocery Store. Battery: 45%.";
      return "📍 **Family Locator**: All members are accounted for.";
    }

    // Intent: ADD MEMBER (Update to generate code)
    if (lowerInput.startsWith("add member") || lowerInput.startsWith("add family")) {
      String name = input.substring(input.indexOf(" ") + 1).replace("member", "").replace("family", "").trim();
      if (!name.isEmpty()) {
        familyMembers.add(name);
        String newCode = name.toUpperCase().substring(0, Math.min(3, name.length())) + "-"
            + (int) (Math.random() * 899 + 100);
        memberCodes.put(name.toLowerCase(), newCode); // Store new code
        return "✅ **Context Update**: Added **" + name + "** to the family circle.\n🔑 **Unique Code**: " + newCode;
      }
    }

    // Intent: LIST FAMILY (Context Awareness)
    if (lowerInput.contains("who is in") || lowerInput.contains("list family")) {
      return "👨‍👩‍👧‍👦 **Family Context**: " + String.join(", ", familyMembers);
    }

    // Intent: ADD ROUTINE
    if (lowerInput.contains("add to routine") || lowerInput.contains("add task")) {
      String task = input.substring(input.indexOf("add") + 3).replace("to routine", "").replace("task", "").trim();
      if (!task.isEmpty()) {
        routineList.add(task);
        return "📝 **Routine Updated**: Added '" + task + "' to the shared family schedule.";
      }
    }

    // Intent: SHOW ROUTINE
    if (lowerInput.contains("routine") || lowerInput.contains("schedule")) {
      if (routineList.isEmpty())
        return "📅 **Family Routine**: No tasks set yet. Try 'Add to routine [task]'.";
      return "📋 **Current Family Routine**:\n- " + String.join("\n- ", routineList);
    }

    // Intent: REMINDER
    if (lowerInput.contains("remind me") || lowerInput.contains("set reminder")) {
      String reminder = input.toLowerCase().replace("remind me to", "").replace("remind me", "")
          .replace("set reminder", "").trim();
      return "⏰ **Reminder Set**: I've scheduled an alert for: '" + reminder + "'.";
    }

    // --- 3. DEMO SEQUENCE SUPPORT (Prof. Evaluation) ---

    // Sequence 1: GREETING
    if (lowerInput.matches(".*(hello|hi|hey).*")) {
      return "Hello! 👋 Harmony AI is online. Active Context: **Multi-Generational Family**. \nTry 'Assign Clean room to Alice' or 'Where is Grandma?'.";
    }

    // Sequence 2: TIME
    if (lowerInput.contains("time")) {
      return "⏰ **Time Check**: It is currently " + LocalTime.now().withNano(0);
    }

    // Sequence 3: DATE
    if (lowerInput.contains("date")) {
      return "📅 **Date Check**: Today is " + LocalDate.now();
    }

    // Sequence 4: HELP/EMERGENCY (Refined)
    if (lowerInput.contains("help") || lowerInput.contains("emergency")) {
      String dadPhone = familyPhones.getOrDefault("dad", "555-0102");
      return "🚨 **EMERGENCY ALERT SENT** 🚨\n\n" +
          "1. **Primary Contact Notified**: Calling **Dad (" + dadPhone + ")**.\n" +
          "2. **Location Shared**: Sending GPS coordinates to Family Group.\n" +
          "3. **Nearby Services**: 🚑 Ambulance dispatched.";
    }

    // --- 4. CONTEXT-SPECIFIC MODULES ---

    // HEALTH
    if (lowerInput.contains("headache") || lowerInput.contains("sick")) {
      return "🩺 **Health Module**: Detected symptom 'Headache'. Recommendation: Hydrate and rest. Monitoring status.";
    }

    // KIDS (Simpler language)
    if (lowerInput.contains("long story")) {
      return "📖 **The Great Harmony Adventure**\n\n" +
          "Once upon a time, in a house filled with laughter and light, there lived a family of explorers. " +
          "Not the kind who sail oceans, but the kind who discover magic in every corner of their home. " +
          "Mom was the Captain of Cozy, Dad was the Knight of the Kitchen, and the children, Alice and Bella, " +
          "were the Wizards of Wonder. One rainy Tuesday, they found a mysterious glowing button in the hallway. " +
          "When Bella pressed it, the house began to float! They drifted above the clouds, meeting friendly " +
          "sky-whales who sang songs about stardust. Grandpa told them stories of the old days when houses " +
          "stayed on the ground, but Grandma just smiled and said, 'Adventure is wherever you choose to be.' " +
          "After a day of soaring, the house gently landed back on its garden, and they realized that while " +
          "the sky was beautiful, the best part of the adventure was being together.";
    }
    if (lowerInput.contains("story") || lowerInput.contains("tale")) {
      String[] stories = {
          "Once upon a time, a little robot 🤖 learned to paint. It painted the whole sky purple! 🎨",
          "A brave bunny 🐰 went to the moon to find the best carrot cake in the galaxy. 🥕",
          "The clouds ☁️ decided to have a race. The fluffy one won because it was light as a feather! 🏁"
      };
      return "📖 **Kids Mode**: " + stories[(int) (Math.random() * stories.length)];
    }

    // ELDER (High contrast/clear info)
    if (lowerInput.contains("medicine") || lowerInput.contains("meds")) {
      return "💊 **Elder Care Module**: \n- Morning: Heart Pill\n- Evening: Blood Pressure";
    }

    // NEW FEATURES - QUOTES, WEATHER, RECIPES (Legacy support)
    if (lowerInput.contains("quote"))
      return "💡 Wisdom: 'Family is strength.'";
    if (lowerInput.contains("weather"))
      return "🌤️ Weather: 24°C Sunny.";
    if (lowerInput.contains("recipe"))
      return "👨‍🍳 Chef: Try Greek Salad! 🥗";

    // DEFAULT (Polite fallback)
    String defaultResponse = "I am listening. 🧠 **Available Commands**:\n- 'Family Code' 🔗\n- 'Assign [Task] to [Name]' 👤\n- 'Turn on lights' 🏠\n- 'Help me' 🚨";

    // PERSONA WRAPPER (Final Tone Adjustment)
    if (currentPersona.equals("Kid")) {
      return "🌈 **Friend Mode**: " + defaultResponse + " Yay! 🎈✨";
    } else if (currentPersona.equals("Mom")) {
      return "🛡️ **Admin Mode**: " + defaultResponse + "\n(Status: System Optimized)";
    } else if (currentPersona.equals("Elder")) {
      return "💙 **Care Mode**: " + defaultResponse + " (Clear view active)";
    }

    return defaultResponse;
  }
}
