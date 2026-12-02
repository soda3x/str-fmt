package com.soda3x.str;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

public final class Str {

  private Str() {
    // prevent instantiation
  }

  /**
   * Shorthand for the {@link #format(String, Object...) format} method
   * 
   * @param template with placeholders
   * @param args     to replace placeholders with, which given a toString will use
   *                 that, but if no toString is available, will reflectively
   *                 print the contents of the object as if it were a POJO (within
   *                 reason)
   * @return Formatted String
   */
  public static String f(String template, Object... args) {
    return format(template, args);
  }

  /**
   * Shorthand for the {@link #format(String, Object...) format} method
   * 
   * @param template with placeholders
   * @param args     to replace placeholders with, which given a toString will use
   *                 that, but if no toString is available, will reflectively
   *                 print the contents of the object as if it were a POJO (within
   *                 reason)
   * @return Formatted String
   */
  public static String fmt(String template, Object... args) {
    return format(template, args);
  }

  /**
   * Formats a template using positional {} or {label} placeholders
   * 
   * @param template with placeholders
   * @param args     to replace placeholders with, which given a toString will use
   *                 that, but if no toString is available, will reflectively
   *                 print the contents of the object as if it were a POJO (within
   *                 reason)
   * @return Formatted String
   */
  public static String format(String template, Object... args) {
    if (template == null) {
      return null;
    }

    Object[] safeArgs = (args == null) ? new Object[0] : args;
    StringBuilder sb = new StringBuilder(template.length() + 32);
    int len = template.length();
    int i = 0;
    int argIndex = 0;

    while (i < len) {
      char c = template.charAt(i);

      if (c == '\\' && i + 1 < len) {
        char next = template.charAt(i + 1);
        if (next == '{' || next == '\\') {
          sb.append(next);
          i += 2;
          continue;
        }
      }

      if (c == '{' && argIndex < safeArgs.length) {
        int closeIndex = template.indexOf('}', i + 1);
        if (closeIndex != -1) {
          sb.append(stringify(safeArgs[argIndex++]));
          i = closeIndex + 1;
          continue;
        }
      }

      sb.append(c);
      i++;
    }

    return sb.toString();
  }

  /**
   * Stringify's an object via reflection, useful in the absence of a
   * {@code toString()}
   * 
   * @param obj to stringify
   * @return Stringified representation of an object
   */
  public static String stringify(Object obj) {
    return stringify(obj, 0, Collections.newSetFromMap(new IdentityHashMap<>()));
  }

  private static String stringify(Object obj, int depth, Set<Object> visited) {
    if (obj == null) {
      return "null";
    }

    Class<?> clazz = obj.getClass();

    if (obj instanceof CharSequence || obj instanceof Character) {
      return obj.toString();
    }
    if (clazz.isPrimitive() || obj instanceof Number || obj instanceof Boolean || obj instanceof Enum<?>) {
      return obj.toString();
    }

    if (visited.contains(obj)) {
      return clazz.getSimpleName() + "(<circular reference>)";
    }

    if (clazz.isArray()) {
      visited.add(obj);
      int length = Array.getLength(obj);
      StringJoiner joiner = new StringJoiner(", ", "[", "]");
      for (int i = 0; i < length; i++) {
        joiner.add(stringify(Array.get(obj, i), depth, visited));
      }
      visited.remove(obj);
      return joiner.toString();
    }

    if (obj instanceof Collection<?> col) {
      visited.add(obj);
      StringJoiner joiner = new StringJoiner(", ", "[", "]");
      for (Object item : col) {
        joiner.add(stringify(item, depth, visited));
      }
      visited.remove(obj);
      return joiner.toString();
    }

    if (obj instanceof Map<?, ?> map) {
      visited.add(obj);
      StringJoiner joiner = new StringJoiner(", ", "{", "}");
      for (Map.Entry<?, ?> entry : map.entrySet()) {
        joiner.add(stringify(entry.getKey(), depth, visited) + "=" + stringify(entry.getValue(), depth, visited));
      }
      visited.remove(obj);
      return joiner.toString();
    }

    if (hasCustomToString(clazz)) {
      return obj.toString();
    }

    visited.add(obj);
    String result = reflectivePrettyPrint(obj, clazz, depth, visited);
    visited.remove(obj);
    return result;
  }

  private static boolean hasCustomToString(Class<?> clazz) {
    try {
      return clazz.getMethod("toString").getDeclaringClass() != Object.class;
    } catch (NoSuchMethodException e) {
      return false;
    }
  }

  private static String reflectivePrettyPrint(Object obj, Class<?> clazz, int depth, Set<Object> visited) {
    String indent = "  ".repeat(depth);
    String fieldIndent = "  ".repeat(depth + 1);

    if (clazz.isRecord()) {
      var components = clazz.getRecordComponents();
      if (components.length == 0) {
        return clazz.getSimpleName() + " {}";
      }
      StringBuilder sb = new StringBuilder();
      sb.append(clazz.getSimpleName()).append(" {\n");
      for (int i = 0; i < components.length; i++) {
        var comp = components[i];
        sb.append(fieldIndent).append(comp.getName()).append(": ");
        try {
          Object value = comp.getAccessor().invoke(obj);
          appendFormattedValue(sb, value, depth + 1, visited);
        } catch (Exception e) {
          sb.append("<error: ").append(e.getClass().getSimpleName()).append(">");
        }
        if (i < components.length - 1)
          sb.append(",");
        sb.append("\n");
      }
      sb.append(indent).append("}");
      return sb.toString();
    }

    List<Field> fields = getAllInstanceFields(clazz);
    if (fields.isEmpty()) {
      return clazz.getSimpleName() + " {}";
    }

    StringBuilder sb = new StringBuilder();
    sb.append(clazz.getSimpleName()).append(" {\n");

    for (int i = 0; i < fields.size(); i++) {
      Field field = fields.get(i);
      sb.append(fieldIndent).append(field.getName()).append(": ");

      Object value;
      try {
        if (!field.canAccess(obj) && !field.trySetAccessible()) {
          sb.append("<inaccessible>");
          if (i < fields.size() - 1)
            sb.append(",");
          sb.append("\n");
          continue;
        }
        value = field.get(obj);
      } catch (Exception e) {
        sb.append("<inaccessible>");
        if (i < fields.size() - 1)
          sb.append(",");
        sb.append("\n");
        continue;
      }

      appendFormattedValue(sb, value, depth + 1, visited);

      if (i < fields.size() - 1) {
        sb.append(",");
      }
      sb.append("\n");
    }

    sb.append(indent).append("}");
    return sb.toString();
  }

  private static void appendFormattedValue(StringBuilder sb, Object value, int depth, Set<Object> visited) {
    if (value instanceof String) {
      sb.append('"').append(value).append('"');
    } else {
      sb.append(stringify(value, depth, visited));
    }
  }

  private static List<Field> getAllInstanceFields(Class<?> clazz) {
    List<Field> fields = new ArrayList<>();
    Class<?> current = clazz;
    while (current != null && current != Object.class) {
      for (Field field : current.getDeclaredFields()) {
        if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
          fields.add(field);
        }
      }
      current = current.getSuperclass();
    }
    return fields;
  }
}
