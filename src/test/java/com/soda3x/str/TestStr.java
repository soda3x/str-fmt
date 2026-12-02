package com.soda3x.str;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.soda3x.str.TestClasses.Car;
import com.soda3x.str.TestClasses.Employee;
import com.soda3x.str.TestClasses.Engine;

class TestStr {

  @Test
  void testStrFormatWithNamedPlaceholders() {
    Assertions.assertEquals("Hello I am Brad and I am a software engineer",
        Str.format("Hello I am {name} and I am a {jobTitle}", "Brad", "software engineer"));
  }

  @Test
  void testStrFormatWithoutNamedPlaceholders() {
    Assertions.assertEquals("Hello I am Brad and I am a software engineer",
        Str.format("Hello I am {} and I am a {}", "Brad", "software engineer"));
  }

  @Test
  void testStrFormatWithNullValue() {
    Assertions.assertEquals("Live null and prosper",
        Str.format("Live {} and {}", null, "prosper"));
  }

  @Test
  void testStrFormatObjectWithToString() {
    Employee e = new Employee("Jack", "Ripper");
    Assertions.assertEquals("Employee: Jack, Ripper",
        Str.format("{}", e));
  }

  @Test
  void testStrFormatCollectionObjectWithToString() {
    List<Employee> employees = List.of(new Employee("Jack", "Ripper"),
        new Employee("Brad", "Software Engineer"));
    Assertions.assertEquals("Employees List: [Employee: Jack, Ripper, Employee: Brad, Software Engineer]",
        Str.format("Employees List: {}", employees));
  }

  @Test
  void testStrFormatObjectWithoutToString() {
    Car c = new Car("Toyota", "Aurion", new Engine("V", 3.5, 6, 200));
    Assertions.assertEquals("""
        Car {
          make: "Toyota",
          model: "Aurion",
          engine: 3.5L V6 @ 200kW
        }""",
        Str.format("{}", c));
  }

  @Test
  void testStrFormatObjectInaccessible() {
    ThreadLocal<String> secret = ThreadLocal.withInitial(() -> "hidden");
    Assertions.assertEquals("""
        SuppliedThreadLocal {
          supplier: <inaccessible>,
          threadLocalHashCode: <inaccessible>
        }""", Str.format("{}", secret));
  }

  @Test
  void testStrFormatEscapeChar() {
    Assertions.assertEquals("Bradley is going to replace {name}",
        Str.format("{name} is going to replace \\{name}", "Bradley"));
  }

  @Test
  void testStrFormatCircularReference() {
    class Node {
      String name;
      Node next;

      Node(String name) {
        this.name = name;
      }
    }
    Node a = new Node("A");
    Node b = new Node("B");
    a.next = b;
    b.next = a;

    Assertions.assertEquals("""
        Node {
          name: "A",
          next: Node {
            name: "B",
            next: Node(<circular reference>)
          }
        }""", Str.format("{}", a));
  }

  @Test
  void testStrFormatArray() {
    int[] numbers = { 1, 2, 3 };
    Assertions.assertEquals("[1, 2, 3]", Str.format("{}", numbers));
  }

  @Test
  void testStrFormatList() {
    Integer[] numbers = { 1, 2, 3 };
    Assertions.assertEquals("[1, 2, 3]", Str.format("{}", Arrays.asList(numbers)));
  }

  @Test
  void testStrFormatMap() {
    int[] numbers = { 1, 2, 3 };
    char[] chars = { 'a', 'b', 'c' };
    Map<String, Object> data = Map.of("nums", numbers, "chars", chars);
    // Maps are not ordered so we cannot guarantee the order the string displays
    // these
    Assertions.assertTrue(Str.format("{}", data).contains("chars=[a, b, c]"));
    Assertions.assertTrue(Str.format("{}", data).contains("nums=[1, 2, 3]"));
  }

  @Test
  void testStrFormatInheritance() {
    class Base {
      String id = "123";
    }
    class Child extends Base {
      String role = "admin";
    }

    Assertions.assertEquals("""
        Child {
          role: "admin",
          id: "123"
        }""", Str.format("{}", new Child()));
  }

  @Test
  void testStrFormatRecord() {
    record TestRecord(String foo, String bar){}
    Assertions.assertEquals("TestRecord[foo=hello, bar=world]", Str.format("{}", new TestRecord("hello", "world")));
  }

  @Test
  void testStrFormatEmptyObject() {
    Assertions.assertEquals("Object {}", Str.format("{}", new Object()));
  }

  @Test
  void testStrFormatEscapedBackslash() {
    Assertions.assertEquals("C:\\Brad", Str.format("C:\\\\{name}", "Brad"));
  }

  @Test
  void testStrFormatNotEnoughArgs() {
    Assertions.assertEquals("Brad and {}", Str.format("{} and {}", "Brad"));
  }

  @Test
  void testStrFormatTooManyArgs() {
    Assertions.assertEquals("Brad", Str.format("{}", "Brad", "Extra"));
  }

  @Test
  void testStrFormatNoPlaceholders() {
    Assertions.assertEquals("No args", Str.format("No args", (Object[]) null));
  }

  @Test
  void testStrFormatNoTemplate() {
    Assertions.assertNull(Str.format(null, "Brad"));
  }

  @Test
  void testStrFormatFmtAlias() {
    Assertions.assertEquals("All your base are belong to us", Str.fmt("All {} base are belong to {}", "your", "us"));
  }

  @Test
  void testStrFormatFAlias() {
    Assertions.assertEquals("Set us up the bomb", Str.f("Set {} up the {}", "us", "bomb"));
  }

}