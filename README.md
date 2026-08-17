# mapstruct-lombok-example

Projeto de estudo em Java 21 demonstrando mapeamento entre DTO e model com
**MapStruct** e **Lombok**, usando **Gradle (Kotlin DSL)** e **Checkstyle**.

O foco é a integração entre as duas bibliotecas de geração de código, que exige
uma configuração específica para funcionarem juntas — detalhe explicado
[mais abaixo](#a-ordem-dos-annotationprocessor-importa).

## Stack

| Ferramenta | Versão |
| --- | --- |
| Java | 21 |
| Gradle | 9.3 (Kotlin DSL) |
| MapStruct | 1.5.5.Final |
| Lombok | 1.18.42 |
| lombok-mapstruct-binding | 0.2.0 |
| Checkstyle | 10.20.2 |

## Estrutura

```
src/main/java/com/henrique/examplegradle/
├── Main.java              # demonstração das conversões
├── dto/UserDTO.java       # id, name, birthday
├── model/UserModel.java   # code, username, birthday
└── mapper/UserMapper.java # interface MapStruct

src/test/java/com/henrique/examplegradle/
└── mapper/UserMapperTest.java
```

O ponto do exemplo é que DTO e model têm a **mesma forma com nomes diferentes**:
`id ↔ code` e `name ↔ username`. O campo `birthday`, por ter nome idêntico nos
dois lados, é mapeado automaticamente pelo MapStruct — sem nenhuma anotação.

## Como rodar

```bash
./gradlew build
```

Compila, gera as implementações do MapStruct e roda o Checkstyle.

Para ver a demonstração, execute a classe `Main` pela IDE (setinha verde ao lado
do método `main`). Saída esperada:

```
UserDTO(id=1, name=Mario, birthday=...)
UserModel(code=2, username=Ana, birthday=...)
```

## A ordem dos `annotationProcessor` importa

Esta é a parte que costuma dar trabalho. No `build.gradle.kts`:

```kotlin
annotationProcessor("org.projectlombok:lombok:$lombokVersion")
annotationProcessor("org.projectlombok:lombok-mapstruct-binding:$lombokMapstructBinding")
annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")
```

Lombok primeiro, binding no meio, MapStruct por último. O
`lombok-mapstruct-binding` existe justamente para forçar o MapStruct a rodar
**depois** que o Lombok já gerou os getters e setters.

Sem ele, o MapStruct não enxerga os métodos de acesso e gera mappers vazios —
que compilam normalmente e só falham em tempo de execução, devolvendo objetos
com todos os campos nulos.

## Inversão automática de mapeamento

O `UserMapper` declara o mapeamento uma única vez:

```java
@Mapping(target = "code", source = "id")
@Mapping(target = "username", source = "name")
UserModel toModel(UserDTO dto);

@InheritInverseConfiguration
UserDTO toDTO(UserModel model);
```

O `@InheritInverseConfiguration` inverte a configuração do método anterior. Isso
evita duas listas espelhadas de `@Mapping` que podem sair de sincronia quando
um campo muda de nome.

O código gerado fica em:

```
build/generated/sources/annotationProcessor/java/main/
```

Vale abrir e ler — é Java comum, sem reflexão, e mostra exatamente o que as
anotações produziram.

## Testes

```bash
./gradlew test
```

O `UserMapperTest` cobre cinco casos: a conversão em cada sentido, a ida e volta
nos dois sentidos, e o tratamento de entrada nula.

Os testes de ida e volta são os mais úteis aqui:

```java
UserDTO resultado = mapper.toDTO(mapper.toModel(original));
assertEquals(original, resultado);
```

Eles verificam que os dois métodos são inversos de verdade. Se alguém alterar um
`@Mapping` e o `@InheritInverseConfiguration` deixar de espelhar corretamente, é
esse teste que quebra — e a comparação funciona porque o `@Data` do Lombok gera
o `equals()` comparando todos os campos.

## Checkstyle

As regras estão em `config/checkstyle/checkstyle.xml`, com `severity=warning`
para não quebrar o build durante o aprendizado.

```bash
./gradlew checkstyleMain
```

Relatório em `build/reports/checkstyle/main.html`.
