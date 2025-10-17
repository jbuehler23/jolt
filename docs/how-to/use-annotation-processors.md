# How to Use Annotation Processors

This guide shows you how to use annotation processors to generate code at compile time.

## What are Annotation Processors?

Annotation processors generate source code during compilation. They enable:
- **Boilerplate reduction**: Auto-generate getters, setters, builders
- **Type safety**: Generate code with compile-time validation
- **Code generation**: Create implementations from interfaces
- **Metadata processing**: Generate configuration from annotations

## Quick Start

Add annotation processor to `Jolt.toml`:

```toml
[dependencies]
"org.projectlombok:lombok" = "1.18.30"

[build]
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor"
]
```

Build your project:

```bash
jolt build
```

Jolt automatically runs annotation processors during compilation.

## Common Annotation Processors

### 1. Lombok

Reduces boilerplate code.

**Add dependency:**

```toml
[dependencies]
"org.projectlombok:lombok" = "1.18.30"

[build]
annotation-processors = ["lombok.launch.AnnotationProcessorHider$AnnotationProcessor"]
```

**Usage:**

```java
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String name;
    private String email;
}
```

Lombok generates:
- Getters and setters (`@Data`)
- Builder pattern (`@Builder`)
- Constructors (`@NoArgsConstructor`, `@AllArgsConstructor`)
- `equals()`, `hashCode()`, `toString()`

**Use the generated code:**

```java
User user = User.builder()
    .id(1L)
    .name("John Doe")
    .email("john@example.com")
    .build();

System.out.println(user.getName());  // John Doe
```

### 2. MapStruct

Type-safe bean mapping.

**Add dependency:**

```toml
[dependencies]
"org.mapstruct:mapstruct" = "1.5.5.Final"

[build]
annotation-processors = ["org.mapstruct.ap.MappingProcessor"]
```

**Define mapper interface:**

```java
import org.mapstruct.*;

@Mapper
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    UserDto toDto(User user);
    User toEntity(UserDto dto);
}
```

**Use the generated mapper:**

```java
User user = new User(1L, "John", "john@example.com");
UserDto dto = UserMapper.INSTANCE.toDto(user);
```

### 3. AutoValue

Immutable value classes.

**Add dependency:**

```toml
[dependencies]
"com.google.auto.value:auto-value-annotations" = "1.10.4"

[build]
annotation-processors = ["com.google.auto.value.processor.AutoValueProcessor"]
```

**Define value class:**

```java
import com.google.auto.value.AutoValue;

@AutoValue
public abstract class Money {
    public abstract String currency();
    public abstract long amount();

    public static Money create(String currency, long amount) {
        return new AutoValue_Money(currency, amount);
    }
}
```

**Usage:**

```java
Money price = Money.create("USD", 1999);
System.out.println(price.currency());  // USD
System.out.println(price.amount());     // 1999
```

### 4. Immutables

Generate immutable objects.

**Add dependency:**

```toml
[dependencies]
"org.immutables:value" = "2.10.0"

[build]
annotation-processors = ["org.immutables.processor.ProxyProcessor"]
```

**Define immutable:**

```java
import org.immutables.value.Value;

@Value.Immutable
public interface Person {
    String name();
    int age();
}
```

**Usage:**

```java
Person person = ImmutablePerson.builder()
    .name("Alice")
    .age(30)
    .build();
```

### 5. Dagger (Dependency Injection)

Compile-time dependency injection.

**Add dependency:**

```toml
[dependencies]
"com.google.dagger:dagger" = "2.50"

[build]
annotation-processors = [
    "dagger.internal.codegen.ComponentProcessor"
]
```

**Define component:**

```java
import dagger.*;
import javax.inject.Inject;

@Component
public interface AppComponent {
    UserService userService();
}

@Singleton
public class UserService {
    @Inject
    public UserService() {}
}
```

**Usage:**

```java
AppComponent component = DaggerAppComponent.create();
UserService service = component.userService();
```

## Configuration

### Annotation Processors

Specify processors in `Jolt.toml`:

```toml
[build]
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
    "org.mapstruct.ap.MappingProcessor"
]
```

### Generated Sources Directory

Configure where generated sources go:

```toml
[build]
generate-sources-dir = "target/generated-sources"
```

Default is `target/generated-sources`.

### Processor Options

Pass options to annotation processors:

```toml
[build]
compiler-args = [
    "-Amapstruct.defaultComponentModel=spring",
    "-Amapstruct.unmappedTargetPolicy=ERROR"
]
```

## Multiple Annotation Processors

Use multiple processors together:

```toml
[dependencies]
"org.projectlombok:lombok" = "1.18.30"
"org.mapstruct:mapstruct" = "1.5.5.Final"

[build]
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
    "org.mapstruct.ap.MappingProcessor"
]
```

**Order matters**: Lombok should run first if MapStruct needs generated getters/setters.

**Example:**

```java
import lombok.Data;
import org.mapstruct.*;

@Data
public class User {
    private Long id;
    private String name;
}

@Data
public class UserDto {
    private Long id;
    private String name;
}

@Mapper
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);
    UserDto toDto(User user);
}
```

## Generated Sources

### View Generated Code

Generated sources are in:

```
target/generated-sources/
```

**Example (Lombok):**

```bash
cat target/generated-sources/lombok/com/example/User.java
```

**Example (MapStruct):**

```bash
cat target/generated-sources/annotations/com/example/UserMapperImpl.java
```

### Include in IDE

IDEs should automatically recognize generated sources. If not, mark the directory as source root.

**IntelliJ IDEA:**
1. Right-click `target/generated-sources`
2. Mark Directory as → Generated Sources Root

**Eclipse:**
1. Right-click `target/generated-sources`
2. Build Path → Use as Source Folder

**VS Code:**
1. Add to `.vscode/settings.json`:
```json
{
    "java.project.sourcePaths": [
        "src/main/java",
        "target/generated-sources"
    ]
}
```

## Debugging Annotation Processors

### Enable Verbose Output

See what processors are doing:

```toml
[build]
compiler-args = ["-verbose", "-Xlint:processing"]
```

Build:

```bash
jolt build
```

### View Processor Messages

Processors print messages during compilation:

```
Note: Processing annotations...
Note: Generated UserMapperImpl
Note: Generated AutoValue_Money
```

### Common Issues

#### Issue 1: Processor Not Running

**Symptom**: Generated code not created

**Solution**: Verify processor is configured:

```toml
[build]
annotation-processors = ["your.processor.ClassName"]
```

#### Issue 2: Generated Code Not Found

**Symptom**: ClassNotFoundException for generated classes

**Solution**: Ensure generated sources dir exists and is in classpath:

```bash
ls -la target/generated-sources
```

#### Issue 3: Processor Conflicts

**Symptom**: Errors about conflicting processors

**Solution**: Adjust processor order:

```toml
[build]
# Lombok first, then MapStruct
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
    "org.mapstruct.ap.MappingProcessor"
]
```

## Advanced Usage

### Custom Annotation Processor

Create your own annotation processor:

**1. Define annotation:**

```java
package com.example;

import java.lang.annotation.*;

@Retention(RetentionPolicy.SOURCE)
@Target(ElementType.TYPE)
public @interface GenerateBuilder {
}
```

**2. Create processor:**

```java
package com.example.processor;

import javax.annotation.processing.*;
import javax.lang.model.element.*;
import java.util.Set;

@SupportedAnnotationTypes("com.example.GenerateBuilder")
@SupportedSourceVersion(SourceVersion.RELEASE_21)
public class BuilderProcessor extends AbstractProcessor {

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        for (Element element : roundEnv.getElementsAnnotatedWith(GenerateBuilder.class)) {
            // Generate builder code
        }
        return true;
    }
}
```

**3. Register processor:**

Create `META-INF/services/javax.annotation.processing.Processor`:

```
com.example.processor.BuilderProcessor
```

**4. Use in projects:**

```toml
[dependencies]
"com.example:my-processor" = "1.0.0"

[build]
annotation-processors = ["com.example.processor.BuilderProcessor"]
```

### Conditional Processing

Enable processors only in certain conditions:

```toml
[build]
# Development: use Lombok
annotation-processors = ["lombok.launch.AnnotationProcessorHider$AnnotationProcessor"]

[build.release]
# Production: no Lombok (already processed)
annotation-processors = []
```

## Framework Integration

### Spring Boot

Spring Boot works seamlessly with annotation processors:

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.projectlombok:lombok" = "1.18.30"
"org.mapstruct:mapstruct" = "1.5.5.Final"

[build]
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
    "org.mapstruct.ap.MappingProcessor",
    "org.springframework.boot.configurationprocessor.ConfigurationMetadataAnnotationProcessor"
]

[dependencies.test]
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

### Quarkus

Quarkus has built-in annotation processor support:

```toml
[dependencies]
"io.quarkus:quarkus-resteasy-reactive" = "3.20.0"
"org.projectlombok:lombok" = "1.18.30"

[build]
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor"
]
```

## Performance

### Incremental Compilation

Annotation processors work with incremental builds:

```bash
# First build: runs all processors
jolt build

# Change one file: only processes changed files
jolt build
```

### Build Time Impact

Typical processor overhead:
- **Lombok**: +0.5-1s
- **MapStruct**: +1-2s
- **Dagger**: +2-5s
- **Custom processors**: varies

### Optimization

Minimize processor overhead:

1. **Use specific processors**: Only include what you need

2. **Avoid unnecessary processing**:
```toml
[build]
# ❌ Processes everything
annotation-processors = ["*"]

# ✅ Only specific processors
annotation-processors = ["lombok.launch.AnnotationProcessorHider$AnnotationProcessor"]
```

3. **Cache generated sources**: Don't clean between builds

## Best Practices

### 1. Document Processor Usage

Document which processors you use:

```toml
[build]
# Lombok: Reduces boilerplate (getters, setters, builders)
# MapStruct: Type-safe bean mapping
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
    "org.mapstruct.ap.MappingProcessor"
]
```

### 2. Version Consistency

Use consistent versions:

```toml
[versions]
lombok = "1.18.30"
mapstruct = "1.5.5.Final"

[dependencies]
"org.projectlombok:lombok" = "{lombok}"
"org.mapstruct:mapstruct" = "{mapstruct}"
```

### 3. Review Generated Code

Periodically review generated code:

```bash
ls target/generated-sources/
cat target/generated-sources/annotations/com/example/UserMapperImpl.java
```

### 4. Test Generated Code

Test that generated code works:

```java
@Test
void testGeneratedMapper() {
    User user = new User(1L, "John");
    UserDto dto = UserMapper.INSTANCE.toDto(user);
    assertEquals("John", dto.getName());
}
```

### 5. IDE Configuration

Configure IDE to recognize generated sources:

```
.idea/
├── compiler.xml          # Configure annotation processing
└── workspace.xml         # Generated sources as source roots
```

## What's Next?

- **[Managing Dependencies](manage-dependencies.md)** - Add processor dependencies
- **[Creating Java Apps](create-java-app.md)** - Use processors in new projects
- **[Reference: Jolt.toml](../reference/jolt-toml-reference.md)** - Complete configuration reference

## Additional Resources

- [Lombok Documentation](https://projectlombok.org/features/)
- [MapStruct Documentation](https://mapstruct.org/)
- [Auto Value](https://github.com/google/auto/tree/main/value)
- [Immutables](https://immutables.github.io/)
- [Dagger](https://dagger.dev/)
- [Annotation Processing API](https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/annotation/processing/package-summary.html)
