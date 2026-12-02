# Str.fmt

Better String formatting in Java (imo)

## Features

* **Familiar log4j style string formatting with a bit more _pizzazz_, with aliases for `Str.format`, `Str.fmt` and `Str.f` for those who wanna go fast:**

  ```java
  import com.soda3x.str.Str;

  // Unnamed placeholders:
  String greeting = Str.format("Hello, {}! You have {} new messages.", "Alice", 3);
  // -> "Hello, Alice! You have 3 new messages."

  // Named placeholders for those who want things to be a bit easier to follow:
  String labeled = Str.fmt("User {id} assigned to {role}", 42, "admin");
  // -> "User 42 assigned to admin"
  ```

  Go really fast and statically import `Str.format`!

  ```java
  import static com.soda3x.str.Str.*;

  String sonic = f("Gotta go {}!", "fast");
  ```

* **Reflective formatting for stubborn objects: Pretty-prints "JSON-like" stringified objects when `toString()` is not implemented:**

  ```java
  record Point(int x, int y) {}

  class Player {
      private final String name;
      private final Point position;

      Player(String name, Point position) {
          this.name = name;
          this.position = position;
      }
  }

  Player player = new Player("Sam", new Point(10, 20));
  String output = Str.fmt("State: {}", player);
  ```

  ```txt
  State: Player {
    name: "Sam",
    position: Point {
      x: 10,
      y: 20
    }
  }
  ```

* **Supports pretty printing of `Arrays`, `Collections` and `Maps`:**

  ```java
  record Stats(int hp, int mp) {}

  Map<String, Object> party = new LinkedHashMap<>();
  party.put("leader", "Aria");
  party.put("stats", new Stats(120, 45));

  String out = Str.fmt("Party: {}", party);
  ```

  ```txt
  Party: {leader=Aria, stats=Stats {
    hp: 120,
    mp: 45
  }}
  ```

## Requirements

* Java 17+


## Download

* Maven:

  ```xml
  <dependency>
    <groupId>com.soda3x</groupId>
    <artifactId>str-fmt</artifactId>
    <version>1.0.0</version>
  </dependency>
  ```

* Gradle (Kotlin):

  ```kotlin
  repositories {
    mavenCentral()
  }

  dependencies {
    implementation("com.soda3x:str-fmt:1.0.0")
  }
  ```

* Gradle (Groovy):

  ```groovy
  repositories {
    mavenCentral()
  }

  dependencies {
    implementation 'com.soda3x:str-fmt:1.0.0'
  }
  ```

* Bazel:

  `MODULE.bazel`

  ```py
  bazel_dep(name = "rules_jvm_external", version = "6.7")

  maven = use_extension("@rules_jvm_external//:extensions.bzl", "maven")
  maven.install(
      artifacts = [
          "com.soda3x:str-fmt:1.0.0",
      ],
      repositories = [
          "https://maven.org",
      ],
  )
  use_repo(maven, "maven")
  ```

  `BUILD.bazel`

  ```py
    deps = [
        "@maven//:com_soda3x_str_fmt",
    ],
)
  ```