# PokeDex

## Integrantes
Raúl Rojas
Diego Hernandez

## Descripción del caso
Registrar Pokémon en PokeDex en una aplicacion de JavaFX

## Modelo
- Elemento principal:
- Pokemon 
Número de Pokédex: Entero positivo entre 1 y 386 (coherente con las 3 
regiones: 1–151 Kanto, 152–251 Johto, 252–386 Hoenn). 
Nombre: Texto obligatorio, no vacío (máximo 40 caracteres). 
Tipo Primario: Lista cerrada (Normal, Fuego, Agua, Planta, Eléctrico, Hielo, 
Lucha, Veneno, Tierra, Volador, Psíquico, Bicho, Roca, Fantasma, Dragón, 
Siniestro, Acero). 
Tipo Secundario: Lista cerrada con los mismos 17 tipos elementales más la 
opción Ninguno. 
Generación: Lista cerrada estricta de 3 opciones (Kanto, Johto, Hoenn). 
Altura: Decimal positivo en metros, rango válido de 0.1 a 20.0 m. 
Peso: Decimal positivo en kilogramos, rango válido de 0.1 a 1000.0 kg.
  
- Tipos:
-  PokemonEstandar
Etapa evolutiva: Lista cerrada (Primera Etapa, Segunda Etapa, Tercera 
Etapa).
Método de evolución: Lista cerrada (Nivel, Piedra Evolutiva, Intercambio, No 
evoluciona). 
-  PokemonLegendario
Categoría mitológica: Texto obligatorio que identifica su rol mitológico (ej. 
"Ave Legendaria", "Guardián de los Mares").
Santuario de aparición: Texto obligatorio con su ubicación singular (ej. "Islas 
Espuma", "Pilar Celeste").

- Valor calculado:  Índice de Investigación Pokédex (IIP)
Regla para PokemonEstandar: Base de 100 pts + (peso × 1.5) + bono por 
etapa evolutiva (+50 si es Primera Etapa, +150 si es Segunda Etapa, +300 si 
es Tercera Etapa).
Regla para PokemonLegendario: Base de 500 pts + (peso × 2.0) + (altura × 
40.0) + bono por generación (+100 si es Kanto, +150 si es Johto, +200 si es 
Hoenn).

- Comportamiento común: Interfaz AnalizablePokedex
generarFichaTecnica(): Retorna una cadena formateada con la síntesis 
taxonómica, generación y clasificación del espécimen. 
evaluarNivelContencion(): Evalúa y retorna el protocolo de manejo 
requerido (Estándar, Reforzado o Crítico) según el Índice de Investigación 
calculado y si el ejemplar es legendario.

- Entidad relacionada: 
- Entrenador
Código de licencia: Identificador único con formato ENT-NNNN (ejemplo: 
ENT-0421). 
Nombre completo: Texto obligatorio (no vacío). 
Región de origen: Lista cerrada (Kanto, Johto, Hoenn). 
Teléfono de contacto: Número entero válido de 9 dígitos.

- Identificador: PKX-NNN
(prefijo fijo "PKX-" seguido de 3 dígitos correspondientes 
al número de Pokédex Nacional entre 001 y 386). No se repite y no es 
editable tras el registro.
Ejemplo válido 1: PKX-025 (Pikachu — Generación Kanto) 
Ejemplo válido 2: PKX-249 (Lugia — Generación Johto)

- Estados: Secuencia de 3 estados 
1. Avistado: Estado inicial al ingresar el registro; ejemplar observado en campo, 
aún sin capturar ni validar. 
2. Capturado: Ejemplar asegurado por el entrenador y en proceso de medición 
biométrica. 
3. Registrado: Estado final; equivale al registro oficial completado y verificado en 
la Pokédex (true).

## Tecnologías
Java 21 · JavaFX · Maven · MySQL (JDBC)

## Estado del proyecto
- [x] Repositorio y proyecto base
- [x] pom.xml con el driver de MySQL
- [x] module-info con JDBC
- [x] .gitignore
- [x] Script SQL y MER
- [x] Modelo
- [x] Base de datos (DAO / Repository)
- [x] Vistas
## Variantes asignadas
- *R2 · Límite por entidad relacionada:* Esta regla crea un limite en la cantidad de Pokémon que puede tener un entrenador (Límite 6), cualquier cantidad que supere este número será arrojado un mensaje de error y no será permitido sobre pasar ese límite.
- *I4 · Indicadores permanentes:* En este requisito de interfaz hace que los datos mostrados en pantalla no se borren una vez cerrada la tabla, y se actualiza una vez ingresado un Pokémon nuevo.

## Cómo ejecutarlo
1. Requisitos: Java Versión 21 y MySQL Workbench
2. Base de datos: Se ejecuta MySQL, se encuentra en ConexionBD
3. Configuración: El usuario y clave se cambia en el mismo ConexionBD
4. Ejecutar: Se ejecuta en HelloApplication