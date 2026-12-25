# Matamoros

**Matamoros** es un mod de Minecraft inspirado en **MITE** (*Minecraft Is Too Easy*) que revisa y amplía varias mecánicas centrales del juego para ofrecer una experiencia de supervivencia más exigente y profunda.

El objetivo de este proyecto es modernizar y reinterpretar las ideas del mod original para que encajen con las versiones más modernas de Minecraft, actualizando las texturas de los objetos y bloques que añade, modificando y ampliando sus mecánicas, e implementando mis propias ideas sobre cómo debería ser el juego.

## Qué cambia en el juego

Un resumen muy breve de lo que ofrece el mod:

- **La experiencia importa de verdad:** Empiezas siendo mucho más frágil y lento que en el Minecraft normal. Subir de nivel no solo sirve para encantar, sino que aumenta tu salud, tu hambre, tu daño y tu velocidad al minar, así que tanto arriesgarte como gastar experiencia son decisiones con peso.
- **Progresión más larga y estructurada:** El salto entre materiales es mucho más gradual e incorpora nuevos metales como la plata, el metal antiguo, el mitril y el adamantio. Cada etapa requiere sus propias mesas de trabajo, hornos capaces de fundir materiales más exigentes y herramientas del nivel adecuado para minar.
- **Un mundo más exigente:** El entorno pide más preparación. Los cultivos y los animales requieren cuidados para salir adelante, el clima y las noches especiales complican las expediciones, y los enemigos son una amenaza real desde el primer día.
- **Dimensiones conectadas:** Ya no puedes saltar directamente al Nether desde la superficie. Primero tendrás que descender hasta el fondo del mundo para abrir paso al inframundo, una dimensión subterránea llena de cavernas y mazmorras que deberás atravesar hasta sus capas más profundas para alcanzar el Nether.

## Requisitos y compatibilidad

### Requisitos
- **Minecraft:** 1.21.1
- **Fabric Loader:** 0.19.5 o superior
- **Fabric API:** 0.116.17 o superior

### Mods recomendados
El mod incluye compatibilidad nativa con los siguientes mods, que aunque son opcionales, se recomienda usarlos:

- **Patchouli:** activa el libro guía integrado del mod (en español e inglés) para consultar las mecánicas dentro del juego sin depender de wikis externas.
- **EMI:** permite consultar todas las recetas del juego normal y del mod.

## Configuración

Al iniciar el juego por primera vez se genera la carpeta `config/matamoros/` con archivos JSON separados por cada sistema, permitiendo ajustar la dificultad y el balance del mod libremente sin tener que modificar el código. Tras editar cualquier archivo, es necesario reiniciar el juego o el servidor para aplicar los cambios.

## Nota sobre el desarrollo

Durante la creación de este mod se ha utilizado IA generativa, principalmente **Gemini** a través de **Antigravity**.

Al comenzar el proyecto no tenía experiencia previa con el entorno de desarrollo de mods ni con el código fuente de Minecraft, y tampoco quería dedicarle demasiado tiempo. Por ello decidí apoyarme en la IA y aprovechar el proceso para poner a prueba sus capacidades en un proyecto real, ya que hasta entonces solo la había usado como herramienta para resolver dudas puntuales.

La mayor ventaja ha sido el ahorro de tiempo al investigar cómo implementar cada mecánica. Para muchos de los cambios del mod es necesario intervenir directamente en el código interno de Minecraft, y la IA ha acelerado enormemente ese proceso: me ha ahorrado horas buscando qué método concreto modificar y descifrando código descompilado que no siempre resulta fácil de leer, ya sea por parámetros sin nombres descriptivos o por una estructura poco intuitiva.

Por otro lado, la parte negativa ha sido tener que revisar y reescribir bastante del código generado, ya que a menudo no cumplía con lo que considero buen código: rápido, legible y fácil de mantener. Con frecuencia perdía el contexto del proyecto y acababa creando lógica innecesaria o duplicando código que ya existía y podía reutilizarse. Además, introducía errores o implementaciones distintas a lo que había pedido, lo que me obligó a leer y entender todo el código generado para garantizar que el mod funcionase exactamente como quería.

Aun así, en general el desarrollo ha ido bastante bien: he podido crear lo que quería en un tiempo que normalmente no habría sido posible, completando el proyecto en un mes y medio.
