# 🎮 Laberinto - Juego de Navegación

Un juego clásico de laberinto en 2D desarrollado en **Java** con interfaz gráfica basada en **Swing**. Navega por el laberinto, recoge items, evita enemigos y completa niveles.

---

## 📋 Contenido

- [Descripción del Juego](#descripción-del-juego)
- [Características](#características)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Instalación y Ejecución](#instalación-y-ejecución)
- [Controles](#controles)
- [Gameplay](#gameplay)
- [Mecánicas de Juego](#mecánicas-de-juego)
- [Archivos de Sonido e Imágenes](#archivos-de-sonido-e-imágenes)
- [Requisitos del Sistema](#requisitos-del-sistema)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Descripción del Juego

**Laberinto** es un juego en el que encarna a un personaje (representado en naranja) que debe:

1. **Navegar** por un laberinto procedural con muros texturizados tipo "galleta"
2. **Recolectar items** (puntos amarillos) esparcidos por el mapa
3. **Evitar enemigos** que patrullan el laberinto
4. **Recoger power-ups** para obtener ventajas temporales
5. **Completar niveles** recogiendo todos los items
6. **Gestionar vidas** (comienza con 3) para no perder el juego

---

## ✨ Características

- ✅ **Gráficos personalizados** con texturas tipo galleta en muros
- ✅ **Sistema de vidas** (comienza con 3, pierdes 1 al chocar con enemigos)
- ✅ **Items y Power-ups** (gomita, chocolate, paleta) con efectos visuales
- ✅ **Enemigos IA** con comportamiento aleatorio (patrulleros)
- ✅ **Sistema de puntuación** en tiempo real
- ✅ **Múltiples niveles** (actualmente 1 mapa disponible, extensible)
- ✅ **HUD completo** mostrando: puntos, nivel, vidas, contador de enemigos
- ✅ **Gestión de sonido** (música de fondo, efectos de recolección)
- ✅ **Animaciones de personaje y enemigos** (con orientación izquierda/derecha)

---

## 📁 Estructura del Proyecto

```
laberinto/
├── src/                          # Código fuente
│   ├── Juego.java               # Clase principal (lógica del juego)
│   ├── Tablero.java             # Panel de renderizado (Swing)
│   ├── Personaje.java           # Lógica del jugador
│   ├── Enemigo.java             # Lógica de enemigos con IA
│   ├── PowerUp.java             # Items especiales
│   ├── Laberinto.java           # Generación de mapas
│   ├── Controles.java           # Entrada de teclado
│   ├── Sonido.java              # Gestión de audio
│   ├── AssetManager.java        # Carga de recursos (imágenes/sonidos)
│   ├── GameState.java           # Enum de estados del juego
│   └── EventoColision.java      # Enum de eventos de colisión
├── bin/                          # Compilados (.class)
├── img/                          # Imágenes (personaje, enemigo, power-ups, fondo)
├── sonido/                       # Archivos de audio (.wav)
├── README.md                     # Este archivo
└── .vscode/                      # Configuración de VS Code
```

---

## 🚀 Instalación y Ejecución

### Requisitos Previos

- **Java Development Kit (JDK) 11+** instalado
- **PowerShell** (Windows) o **Terminal** (Mac/Linux)
- Archivos de recurso (`img/` y `sonido/`) en la raíz del proyecto

### Pasos para Compilar y Ejecutar

#### 1. **Compilar el Código**

```powershell
javac -d bin src\*.java
```

Esto generará los archivos `.class` en la carpeta `bin/`.

#### 2. **Ejecutar el Juego**

```powershell
java -cp bin Juego
```

La ventana del juego se abrirá automáticamente.

#### Alternativa: Compilar y Ejecutar en una Sola Línea

```powershell
javac -d bin src\*.java ; java -cp bin Juego
```

---

## 🎮 Controles

| Tecla | Acción |
|-------|--------|
| **↑ (Arriba)** | Mover personaje hacia arriba |
| **↓ (Abajo)** | Mover personaje hacia abajo |
| **← (Izquierda)** | Mover personaje hacia la izquierda |
| **→ (Derecha)** | Mover personaje hacia la derecha |

> **Nota**: Para que los controles funcionen, asegúrate de que la ventana del juego esté enfocada (haz clic dentro de ella).

---

## 🎲 Gameplay

### Objetivo Principal
Recoge todos los **items amarillos** (puntos) esparcidos por el laberinto para completar el nivel. Una vez recolectados todos, pasarás al siguiente nivel.

### Puntuación
- Cada item recogido: **+1 punto**
- Los enemigos no restan puntos directamente, pero reducen vidas
- La puntuación total aparece en el HUD superior izquierdo

### Vidas y Game Over
- Comienza con **3 vidas**
- Pierdes 1 vida al colisionar con un enemigo
- El nivel se reinicia automáticamente tras perder una vida
- Si llegas a 0 vidas: **GAME OVER** (fin del juego)

---

## ⚙️ Mecánicas de Juego

### Items (Puntos Amarillos)
- **Ubicación**: Distribuidos por todo el laberinto
- **Efecto**: Aumenta puntuación en 1
- **Recolección**: Automática al pasar sobre ellos

### Power-ups (Items Especiales)

| Tipo | Símbolo | Ubicación | Efecto |
|------|---------|-----------|--------|
| **Gomita** | Azul | Mapa (celda 3) | Enemigos se vuelven asustados/vulnerables |
| **Chocolate** | Marrón | Mapa (celda 4) | Velocidad aumentada (futuro) |
| **Paleta** | Rosa | Mapa (celda 5) | Efecto especial (futuro) |

### Enemigos
- **Cantidad**: 1–4 según tamaño del mapa
- **Comportamiento**: Patrulla aleatoria (se mueven en direcciones aleatorias)
- **Velocidad**: Moderada (no extremadamente rápidos)
- **Colisión**: Pierdes 1 vida si tocas un enemigo
- **Defensa**: Si recoges "Gomita", los enemigos pueden ser vulnerables (en desarrollo)

---

## 🎨 Texturas y Gráficos

### Muros del Laberinto
Los muros ahora tienen una **textura tipo galleta** con:
- Colores cálidos (marrón claro/beige)
- Líneas diagonales cruzadas
- Puntos oscuros tipo "chips"
- Borde definido para profundidad

### Colores del HUD
- **Puntos**: Amarillo
- **Nivel**: Cian
- **Vidas**: Rojo (corazones)
- **Enemigos**: Blanco

---

## 🔊 Archivos de Sonido e Imágenes

### Sonidos Requeridos
Coloca los siguientes archivos en la carpeta `sonido/`:

| Archivo | Descripción |
|---------|-------------|
| `juego.wav` | Música de fondo (en loop) |
| `mover.wav` | Sonido de paso del personaje |
| `recoegr.wav` | Sonido al recoger items |
| `perder.wav` | Sonido al perder una vida |
| `golpe.wav` | Efecto de colisión |
| `correr.wav` | Sonido de carrera (opcional) |
| `saltar.wav` | Sonido de salto (opcional) |
| `risa.wav` | Risa de enemigo (opcional) |
| `victoria.wav` | Sonido de victoria final (opcional) |

> **Nota**: Si algún archivo falta, el juego seguirá funcionando (mostrará un aviso, pero no crasheará).

### Imágenes Requeridas
Coloca los siguientes archivos en la carpeta `img/`:

| Archivo | Descripción |
|---------|-------------|
| `personaje.gif` | Sprite animado del personaje |
| `enemigo.gif` | Sprite animado del enemigo |
| `gomita.png` | Power-up Gomita |
| `chocolate.jpg` | Power-up Chocolate |
| `paleta.png` | Power-up Paleta |
| `fondo.jpg` | Imagen de fondo (opcional) |

> **Nota**: Si las imágenes no se encuentran, el juego usará formas geométricas como fallback.

---

## 💻 Requisitos del Sistema

- **Sistema Operativo**: Windows 10+, macOS 10.14+, Linux (cualquier distro con JDK)
- **Memoria RAM**: Mínimo 512 MB, recomendado 2 GB+
- **Resolución de Pantalla**: Mínimo 1024×768 píxeles
- **Java Runtime**: JDK 11 o superior

---

## 🛠️ Desarrollo

### Clases Principales

#### `Juego.java`
- Controla la lógica general del juego
- Gestiona niveles, vidas, enemigos y power-ups
- Loop principal (Timer cada 16ms ≈ 60 FPS)

#### `Tablero.java`
- Panel de Swing que renderiza el laberinto
- Dibuja personaje, enemigos, items, HUD
- Textura tipo galleta en muros

#### `Personaje.java`
- Posición y movimiento del jugador
- Gestión de puntuación
- Colisión con items

#### `Enemigo.java`
- IA con patrones de movimiento
- Tipos de IA: PERSEGUIDOR, PATRULLERO, CAZADOR
- Animación y orientación

#### `PowerUp.java`
- Items especiales coleccionables
- Tipos: GOMITA, CHOCOLATE, PALETA
- Animación de giro

#### `Laberinto.java`
- Define mapas del juego
- Constantes de celda (MURO, CAMINO, ITEM, etc.)
- Método para obtener mapa según nivel

---

## 🐛 Troubleshooting

### El juego no compila
**Error**: `Cannot find symbol` o `cannot be resolved`
- **Solución**: Verifica que todos los archivos `.java` están en `src/` y ejecuta: `javac -d bin src\*.java`

### Las teclas no funcionan
**Error**: El personaje no responde a las flechas
- **Solución**: Haz clic en la ventana del juego para darle foco, luego presiona las flechas.

### No se escucha música/sonidos
**Error**: Avisos de "Sonido no encontrado"
- **Solución**: Verifica que los archivos `.wav` están en la carpeta `sonido/` con los nombres exactos.

### Las imágenes no aparecen
**Error**: Personaje/enemigo/items se dibujan como rectángulos
- **Solución**: Coloca los archivos de imagen en `img/` con los nombres correctos, o ignora (el fallback dibuja formas).

### Game Over inmediato
**Error**: Pantalla de "Juego terminado" al iniciar
- **Solución**: Este problema está corregido en la versión actual. Si persiste, recompila con: `javac -d bin src\*.java`

---



