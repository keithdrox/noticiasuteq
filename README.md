# UTEQ Noticias

Aplicación Android nativa que muestra la información institucional de la Universidad
Técnica Estatal de Quevedo (UTEQ): **noticias**, **videos** de resúmenes semanales y
**revistas** mensuales.

Los datos se consumen directamente desde **Supabase (PostgreSQL + PostgREST)** mediante
el SDK oficial de Kotlin.

## Capturas

| Menú | Noticias | Videos | Revistas |
|:---:|:---:|:---:|:---:|
| Pantalla de inicio con los tres módulos | Categoría, titular, portada 16:9, fecha y enlace | Título, miniatura, fecha y enlace a YouTube | Portada 3:4, título, año/mes y enlace al PDF |

> Las capturas del informe están en la carpeta de entrega, no en el repositorio.

## Tecnologías

- **Kotlin** 2.2.10 · Android Studio · Gradle 9.6
- **supabase-kt** 3.2.0 (`postgrest-kt`) + Ktor 3.2.0
- **kotlinx.serialization** para el mapeo JSON → objetos
- **Glide** 4.16.0 para las imágenes remotas
- **Material 3** y colores institucionales UTEQ

## Estructura

```
app/src/main/java/com/example/noticiasuteq/
├── MainActivity.kt                  menú principal
├── data/
│   ├── SupabaseManager.kt           cliente único (URL y key vía BuildConfig)
│   └── SupabaseErrorHandler.kt      diálogo de errores de PostgREST
├── model/                           Noticia · Video · Revista (@Serializable)
└── ui/
    ├── noticias/                    NoticiasActivity + NoticiaAdapter
    ├── videos/                      VideosActivity   + VideoAdapter
    └── revistas/                    RevistasActivity + RevistaAdapter
```

Cada adaptador es propio (`ArrayAdapter` + `ViewHolder` + reutilización de `convertView`).

## Configuración

### 1. Credenciales

Copia `local.properties.example` como `local.properties` (Android Studio lo crea solo al
abrir el proyecto, pero debe contener también las claves):

```properties
SUPABASE_URL=https://TU-PROYECTO.supabase.co
SUPABASE_ANON_KEY=TU_CLAVE_PUBLICABLE
```

`local.properties` está en `.gitignore`: las credenciales nunca se suben al repositorio.
Usa siempre la clave **publicable / anon**; nunca `service_role` en un cliente Android.

### 2. Base de datos

El proyecto espera tres tablas en el esquema `public`, con lectura pública (RLS
habilitado y política `SELECT` para `anon`):

- `noticias (id, titulo, categoria, fecha_publicacion, url, imagen, datos_api)`
- `videos_youtube (id, titulo, fecha_publicacion, url, imagen, datos_api)`
- `revistas (id, titulo, anio, mes, url, imagen, datos_api)`

`datos_api` (`jsonb`) no se usa en la app: el modelo no la declara y el decodificador
ignora las claves desconocidas.

## Ejecución

1. Abrir el proyecto en Android Studio y sincronizar Gradle.
2. Verificar que `local.properties` tenga `SUPABASE_URL` y `SUPABASE_ANON_KEY`.
3. Ejecutar la app en un dispositivo o emulador con conexión a Internet.

La app abre en el menú principal y desde ahí se accede a Noticias, Videos y Revistas.

## Autor

**Justyn Keith Cruz Perez**
Universidad Técnica Estatal de Quevedo — Aplicaciones Móviles
