# Guía completa de MyMail

Esta guía explica **cómo construir MyMail desde cero**, paso a paso, siguiendo los patrones de clase:

- **Fragments**: proyecto `Fragments`, con `DataFragment`, `DetailsFragment`, `DetailsActivity` y `layout-land`.
- **Realm**: proyecto `Habitat`, con `MyApplication` y `ViviendaRepository`.

Hay mucha explicación sobre **layouts**: qué hace cada atributo, por qué se pone y cómo crear cada archivo a mano.

---

## Índice

- [0. Qué vamos a construir](#0-qué-vamos-a-construir)
- [Parte A — Cómo funcionan los layouts (teoría que usarás en todos los pasos)](#parte-a--cómo-funcionan-los-layouts)
- [Parte B — Pasos](#parte-b--pasos)
  - [Paso 1 — Gradle y Realm](#paso-1--gradle-y-realm)
  - [Paso 2 — Modelo: `Mail` y `Util`](#paso-2--modelo-mail-y-util)
  - [Paso 3 — `MyApplication` y manifest](#paso-3--myapplication-y-manifest)
  - [Paso 4 — `MailRepository`](#paso-4--mailrepository)
  - [Paso 5 — Drawable del círculo `bg_circle.xml`](#paso-5--drawable-del-círculo)
  - [Paso 6 — Layout de cada correo `mail_list.xml`](#paso-6--layout-de-cada-correo-mail_listxml)
  - [Paso 7 — `MailAdapter`](#paso-7--mailadapter)
  - [Paso 8 — Fragment de la lista](#paso-8--fragment-de-la-lista)
  - [Paso 9 — Fragment del detalle](#paso-9--fragment-del-detalle)
  - [Paso 10 — `activity_main.xml` (vertical)](#paso-10--activity_mainxml-vertical)
  - [Paso 11 — `DetailsActivity`](#paso-11--detailsactivity)
  - [Paso 12 — `MainActivity`](#paso-12--mainactivity)
  - [Paso 13 — `layout-land/activity_main.xml` (dos paneles)](#paso-13--layout-landactivity_mainxml-dos-paneles)
  - [Paso 14 — Probar](#paso-14--probar)
  - [Paso 15 — (Opcional) Barra naranja](#paso-15--opcional-barra-naranja)
- [Errores típicos](#errores-típicos)
- [Checklist final](#checklist-final)
- [Resumen: cómo funciona todo](#resumen-cómo-funciona-todo)

---

## 0. Qué vamos a construir

**Vertical (móvil):** dos pantallas.

```
┌──────────────────────┐            ┌──────────────────────┐
│ (a) Presupuesto 2017 │   click    │ Subject: Presupuesto │
│     Hola Alejandro…  │ ─────────► │ From: antonio@…      │
│ (c) Cena Empresa     │  Intent    │                      │
│     Queridos amigos… │            │ Hola Alejandro, este │
│ …                    │            │ es el presupuesto …  │
└──────────────────────┘            └──────────────────────┘
     MainActivity                        DetailsActivity
  (MailListFragment)                    (DetailsFragment)
```

**Horizontal ("tablet"):** una sola pantalla con dos paneles, 40 % y 60 %. Es el mismo concepto que el proyecto `Fragments`: horizontal = `layout-land`.

```
┌───────────────┬──────────────────────────┐
│ (a) Presup…   │ Subject: Presupuesto 2017│
│ (c) Cena…     │ From: antonio@gmail.com  │
│ (p) Partida…  │                          │
│ …             │ Hola Alejandro, este es… │
└───────────────┴──────────────────────────┘
   40 %                 60 %
      MainActivity (los dos fragments)
```

### Cómo fluye un click

```
MailAdapter (click en una fila)
   └─► OnItemClickListener.onItemClick(mail)          ← interfaz del adapter
         └─► MailListFragment: callback.sendMail(mail)    ← interfaz del fragment
               └─► MainActivity.sendMail(mail)
                     ├─ isMultipanel = true  → detailsFragment.renderMail(...)
                     └─ isMultipanel = false → Intent a DetailsActivity
                                                 └─► detailsFragment.renderMail(...)
```

### Equivalencias con los proyectos de clase

| Clase                                   | MyMail                                   |
|-----------------------------------------|------------------------------------------|
| `DataFragment`                          | `MailListFragment`                       |
| `DataFragment.DataListener`             | `MailListFragment.MailListener`          |
| `sendData(String data)`                 | `sendMail(Mail mail)`                    |
| `DetailsFragment.renderData(String)`    | `DetailsFragment.renderMail(String, String, String)` |
| `DetailsActivity`                       | `DetailsActivity`                        |
| `layout-land/activity_main.xml`         | `layout-land/activity_main.xml`          |
| Habitat `MyApplication`                 | `MyApplication`                          |
| Habitat `ViviendaRepository`            | `MailRepository`                         |

### Estructura final

```
app/src/main/
├── AndroidManifest.xml
├── java/org/cuatrovientos/mymail/
│   ├── activities/    MainActivity, DetailsActivity
│   ├── adapters/      MailAdapter
│   ├── app/           MyApplication
│   ├── fragments/     MailListFragment, DetailsFragment
│   ├── model/         Mail, Util
│   └── repositories/  MailRepository
└── res/
    ├── drawable/      bg_circle.xml
    ├── layout/        activity_main.xml, activity_details.xml,
    │                  fragment_mail_list.xml, fragment_details.xml, mail_list.xml
    └── layout-land/   activity_main.xml
```

---

# Parte A — Cómo funcionan los layouts

Léete esta parte antes de los pasos. Todo lo que aparece en los XML de la Parte B se explica aquí.

## A.1 Qué es un layout y dónde vive

Un layout es un archivo XML en `res/layout/` que describe **qué vistas hay en pantalla y cómo se colocan**. Desde Java se usa con `R.layout.nombre_del_archivo`:

- En una Activity: `setContentView(R.layout.activity_main);`
- En un Fragment: `inflater.inflate(R.layout.fragment_details, container, false);`
- En un Adapter: `LayoutInflater.from(...).inflate(R.layout.mail_list, parent, false);`

"Inflar" significa leer el XML y convertirlo en objetos `View` de Java.

**Reglas del nombre del archivo:** solo minúsculas, números y `_`. Por ejemplo, `mail_list.xml` es válido y `MailList.xml` da error.

## A.2 Cómo crear un layout a mano

### Opción 1: con el asistente (recomendada)

1. Panel izquierdo en vista **Android**. Clic derecho en `res/layout` → **New → Layout Resource File**.
2. **File name:** `fragment_details`, sin `.xml`.
3. **Root element:** escribe `LinearLayout`. Por defecto pone ConstraintLayout; cámbialo.
4. OK.
5. Arriba a la derecha del editor hay tres botones: **Code / Split / Design**. Pulsa **Code** para escribir el XML a mano, o **Split** para ver el XML y la vista previa a la vez.

### Opción 2: sin asistente

1. Cambia el panel izquierdo de **Android** a **Project**. Es el desplegable de arriba del panel.
2. Navega a `app/src/main/res/layout/`.
3. Clic derecho → **New → File** → `fragment_details.xml`.
4. Pega el XML, que debe empezar por `<?xml version="1.0" encoding="utf-8"?>`.

## A.3 Anatomía de un XML de layout

```xml
<?xml version="1.0" encoding="utf-8"?>                                 <!-- 1. Cabecera -->
<LinearLayout                                                          <!-- 2. Vista raíz -->
    xmlns:android="http://schemas.android.com/apk/res/android"         <!-- 3. Namespaces -->
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"                                             <!-- 4. Atributos -->
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    tools:context=".activities.MainActivity">

    <TextView ... />                                                   <!-- 5. Hijos -->

</LinearLayout>
```

1. **Cabecera:** siempre igual.
2. **Vista raíz:** solo puede haber **una**. Todo lo demás va dentro.
3. **Namespaces:** se declaran **solo en la raíz**.
   - `android:` son atributos reales de Android.
   - `app:` son atributos de librerías, como ConstraintLayout o Material.
   - `tools:` son atributos **que solo usa el editor** para la vista previa. Se ignoran al ejecutar.
4. **Atributos** de esa vista.
5. **Hijos:** vistas dentro de la raíz. Pueden ser otros layouts, como un LinearLayout dentro de otro.

Una vista sin hijos se cierra con `/>`, por ejemplo `<TextView ... />`. Una vista con hijos se cierra con su etiqueta, por ejemplo `<LinearLayout> ... </LinearLayout>`.

## A.4 Tamaño: `layout_width` y `layout_height`

**Toda vista los necesita los dos.** Si falta uno, el editor marca error.

| Valor | Significado | Ejemplo en MyMail |
|---|---|---|
| `match_parent` | Ocupa todo lo que le deja su padre | La lista ocupa toda la pantalla |
| `wrap_content` | Ocupa lo justo para su contenido | Un TextView del tamaño de su texto |
| `40dp` (fijo) | Tamaño exacto | El círculo: 40dp × 40dp |
| `0dp` + `layout_weight` | "Repártete el espacio con tus hermanos según el peso" | Panel 40 % / 60 % |

**Unidades:**
- `dp`: para tamaños, márgenes y padding. Se ve igual en cualquier densidad de pantalla.
- `sp`: **solo para `textSize`**. Es como dp, pero respeta el tamaño de letra que el usuario haya elegido en el móvil.

## A.5 LinearLayout: el único layout que usamos

Un `LinearLayout` coloca sus hijos **uno detrás de otro**, en una sola dirección:

```
android:orientation="vertical"       android:orientation="horizontal"
┌─────────────┐                      ┌────┬────┬────┐
│   hijo 1    │                      │ h1 │ h2 │ h3 │
├─────────────┤                      └────┴────┴────┘
│   hijo 2    │
├─────────────┤
│   hijo 3    │
└─────────────┘
```

Para combinar direcciones se **anidan**. Por ejemplo, la fila de cada correo es un LinearLayout horizontal (círculo | textos), y los textos van dentro de un LinearLayout vertical (asunto encima del cuerpo).

### `layout_weight`: repartir espacio en proporción

En la dirección del LinearLayout (el ancho si es horizontal, el alto si es vertical):

1. Pon esa medida a **`0dp`**.
2. Pon `layout_weight` a cada hijo.
3. Android **reparte el espacio sobrante** en proporción a los pesos.

```
Pantalla de 1001dp de ancho, horizontal:
  fragment lista   width=0dp weight=40
  View separador   width=1dp            ← fijo, se resta primero: quedan 1000dp
  fragment detalle width=0dp weight=60

  lista   = 1000 × 40 / (40+60) = 400dp
  detalle = 1000 × 60 / (40+60) = 600dp
```

Si pones `match_parent` en lugar de `0dp` junto con un peso, el reparto **sale al revés o descuadrado**. Con pesos, usa siempre `0dp`.

Los pesos no tienen que sumar 100. `2` y `3` daría el mismo 40/60. Usamos 40 y 60 porque se lee directamente como porcentaje.

## A.6 `padding` vs `margin`

```
        margin (fuera)
   ┌─────────────────────────┐
   │  ┌───────────────────┐  │
   │  │  padding (dentro) │  │
   │  │   ┌───────────┐   │  │
   │  │   │ contenido │   │  │
   │  │   └───────────┘   │  │
   │  └───────────────────┘  │
   └─────────────────────────┘
```

- `padding`: espacio **entre el borde de la vista y su contenido**. El fondo de la vista lo cubre.
- `layout_margin`: espacio **entre la vista y lo que tiene alrededor**. El fondo no lo cubre.
- Variantes: `paddingStart`, `paddingTop`, `layout_marginStart`, `layout_marginTop`, etc. `Start` es la izquierda en idiomas que se leen de izquierda a derecha.

## A.7 `gravity` vs `layout_gravity`

- `android:gravity`: cómo se colocan **los hijos o el texto dentro de esta vista**.
  En el círculo, `gravity="center"` centra la letra dentro del TextView.
- `android:layout_gravity`: cómo se coloca **esta vista dentro de su padre**.

En la fila del correo, `gravity="center_vertical"` en el LinearLayout centra verticalmente el círculo y los textos.

## A.8 Los ids: `@+id/` y `@id/`

```xml
android:id="@+id/tvSubject"
```

- `@+id/nombre`: **crea** el id. El `+` significa "añádelo a la clase R si no existe".
- Desde Java: `view.findViewById(R.id.tvSubject)`.
- Solo necesitan id las vistas que tocas desde Java. Las etiquetas fijas "Subject:" y "From:" no lo llevan.
- **Convención:** prefijo según el tipo. `tv` = TextView, `rv` / `recyclerView` = RecyclerView.

**Importante para este proyecto:** si dos layouts representan "lo mismo" en distintas orientaciones, por ejemplo `layout/activity_main.xml` y `layout-land/activity_main.xml`, **los ids que comparten deben llamarse igual**. Así el mismo código Java funciona con los dos.

## A.9 La etiqueta `<fragment>`

Mete un Fragment **directamente en el XML** de una Activity:

```xml
<fragment
    android:id="@+id/detailsFragment"
    android:name="org.cuatrovientos.mymail.fragments.DetailsFragment"
    tools:layout="@layout/fragment_details"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

- `android:name`: la clase del fragment con el **paquete completo**. Si está mal escrito, la app peta con *"Error inflating class fragment"*.
- `android:id`: **obligatorio**. Sirve para encontrarlo desde Java con `getSupportFragmentManager().findFragmentById(R.id.detailsFragment)`.
- `tools:layout`: solo sirve para que la vista previa del editor muestre el contenido del fragment. No afecta al ejecutar.

**Cuándo existe el fragment:** durante `setContentView(...)`, Android crea el fragment y llama a su `onAttach` y su `onCreateView`. Por eso, **justo después de `setContentView`** ya puedes buscarlo y llamar a `renderMail(...)`. Es lo que hace `DetailsActivity` en el proyecto de clase.

## A.10 Calificadores: `layout` vs `layout-land`

Android elige automáticamente qué carpeta usar según el dispositivo:

| Carpeta | Se usa cuando… |
|---|---|
| `res/layout/` | Por defecto, en vertical |
| `res/layout-land/` | La pantalla está en **horizontal** (landscape) |

- Los dos archivos tienen **el mismo nombre**: `activity_main.xml`. Java siempre dice `R.layout.activity_main` y Android elige la carpeta.
- **Al girar el dispositivo, Android destruye la Activity y la vuelve a crear** con el otro layout. Por eso `setMultipanel()` se calcula en cada `onCreate`.
- Si un archivo **no existe** en `layout-land/`, Android usa el de `layout/`. Por eso `activity_details.xml` solo existe en `layout/`.

**Cómo crear `layout-land` a mano:**

- **Con asistente:** clic derecho en `res` → **New → Android Resource File** → File name `activity_main`, Resource type **Layout** → en *Available qualifiers* selecciona **Orientation** → pulsa `>>` → elige **Landscape** → OK. Crea la carpeta y el archivo.
- **Sin asistente:** vista **Project** → clic derecho en `app/src/main/res` → **New → Directory** → `layout-land` → clic derecho en la carpeta nueva → **New → File** → `activity_main.xml`.

> En la vista **Android** del panel no verás una carpeta `layout-land`. Verás `activity_main.xml` dentro de `layout` como si fuera una carpeta, con dos archivos dentro: uno normal y otro con `(land)`. Es lo mismo, solo se muestra agrupado.

## A.11 Drawables de forma (`shape`)

En `res/drawable/` puedes crear **dibujos en XML**, sin imágenes:

```xml
<shape android:shape="oval">        <!-- rectangle | oval | line | ring -->
    <solid android:color="..." />   <!-- relleno -->
</shape>
```

Se usan como fondo con `android:background="@drawable/nombre"`. Un `oval` dentro de una vista **cuadrada** (mismo ancho que alto) da un círculo perfecto.

---

# Parte B — Pasos

Después de cada paso, haz **Build → Make Project** (Ctrl+F9) para detectar errores pronto.

## Paso 1 — Gradle y Realm

Realm usa un **plugin de Gradle antiguo** que no funciona con AGP 9. Por eso el proyecto baja a **AGP 8.9.1 / Gradle 8.12**.

### 1.1 `gradle/libs.versions.toml`

```toml
[versions]
agp = "8.9.1"
# ...
recyclerview = "1.4.0"

[libraries]
# ...
recyclerview = { group = "androidx.recyclerview", name = "recyclerview", version.ref = "recyclerview" }
```

### 1.2 `gradle/wrapper/gradle-wrapper.properties`

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.12-bin.zip
```

Quita la línea `distributionSha256Sum` si la hay, porque es de la versión anterior.

### 1.3 `gradle/gradle-daemon-jvm.properties`

```properties
toolchainVersion=21
```

### 1.4 `build.gradle.kts` (el de la **raíz** del proyecto)

```kotlin
buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        // Debe coincidir con "agp" en gradle/libs.versions.toml
        classpath("com.android.tools.build:gradle:8.9.1")
        classpath("io.realm:realm-gradle-plugin:10.15.1")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}
```

### 1.5 `app/build.gradle.kts` (el del **módulo app**)

```kotlin
plugins {
    alias(libs.plugins.android.application)
    id("realm-android")          // ← el plugin de Realm
}

android {
    namespace = "org.cuatrovientos.mymail"
    compileSdk = 36
    defaultConfig {
        // ...
        minSdk = 24
        targetSdk = 36
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    // ...
}

dependencies {
    // ...
    implementation(libs.recyclerview)   // ← la lista
}
```

### 1.6 `gradle.properties`

Añade al final:

```properties
android.useAndroidX=true
```

Pulsa **Sync Now**, la barra amarilla de arriba, y espera a que termine sin errores.

---

## Paso 2 — Modelo: `Mail` y `Util`

Paquete `model`. Clic derecho en `org.cuatrovientos.mymail` → **New → Package** → `model`.

### 2.1 `Mail.java`

Para que Realm pueda guardar una clase:
- La clase **extiende `RealmObject`**.
- Tiene un campo con `@PrimaryKey`, que es el identificador único.
- Tiene un **constructor vacío público**, porque Realm lo usa para crear objetos al leer de la BD.

```java
package org.cuatrovientos.mymail.model;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class Mail extends RealmObject {
    @PrimaryKey
    private int id;
    private String Subject;
    private String Message;
    private String SenderName;
    private String color;

    // Realm necesita un constructor público sin parámetros
    public Mail() {
    }

    // Lo usa Util para crear los correos de prueba (sin id todavía)
    public Mail(String subject, String message, String senderName) {
        this.Subject = subject;
        this.Message = message;
        this.SenderName = senderName;
        this.color = Util.getRandomColor();
    }

    // Lo usa el repositorio para crear los correos con id antes de guardarlos
    public Mail(int id, String subject, String message, String senderName, String color) {
        this.id = id;
        this.Subject = subject;
        this.Message = message;
        this.SenderName = senderName;
        this.color = color;              // ¡el que llega por parámetro, no uno nuevo!
    }

    public int getId() { return id; }

    public String getSubject() { return Subject; }
    public void setSubject(String subject) { Subject = subject; }

    public String getMessage() { return Message; }
    public void setMessage(String message) { Message = message; }

    public String getSenderName() { return SenderName; }
    public void setSenderName(String senderName) { SenderName = senderName; }

    public String getColor() { return color; }
}
```

> Las consultas de Realm usan **el nombre del campo tal cual**: `equalTo("id", ...)`. Si algún día filtras por asunto, sería `"Subject"`, con mayúscula, porque así se llama el campo.

### 2.2 `Util.java`

La proporciona el profesor. Lo importante es que `getRandomColor()` devuelva el color **con `#`**, porque `Color.parseColor()` lo necesita:

```java
public static String[] colors = new String[]
        {"F44336", "E91E63", "9C27B0", "673AB7", "3F51B5",
         "03A9F4", "009688", "4CAF50", "CDDC39", "FFC107",
         "FF5722", "795548", "9E9E9E", "455A64", "FF9800"};

public static List<Mail> getDummyData() {
    return new ArrayList<Mail>() {{
        add(new Mail("Presupuesto 2017", "Hola Alejandro, ...", "antonio@gmail.com"));
        // ... resto de correos del profesor
    }};
}

public static String getRandomColor() {
    int randomNumber = new Random().nextInt(colors.length);
    return "#" + colors[randomNumber];
}
```

---

## Paso 3 — `MyApplication` y manifest

Realm tiene que **inicializarse una sola vez, antes que nada**. El sitio para eso es una clase `Application`, que Android crea antes que cualquier Activity.

### 3.1 `app/MyApplication.java`

Paquete `app`. El código es igual que en Habitat:

```java
package org.cuatrovientos.mymail.app;

import android.app.Application;

import org.cuatrovientos.mymail.model.Mail;

import java.util.concurrent.atomic.AtomicInteger;

import io.realm.Realm;
import io.realm.RealmConfiguration;
import io.realm.RealmObject;
import io.realm.RealmResults;

public class MyApplication extends Application {
    // Último id usado. Sirve para dar ids nuevos si algún día se añaden correos.
    public static AtomicInteger mailId = new AtomicInteger();

    @Override
    public void onCreate() {
        super.onCreate();
        setUpRealmConfig();
        Realm realm = Realm.getDefaultInstance();
        mailId = getIdByTable(realm, Mail.class);
        realm.close();
    }

    private void setUpRealmConfig() {
        Realm.init(getApplicationContext());
        RealmConfiguration config = new RealmConfiguration.Builder()
                .allowWritesOnUiThread(true)        // permite escribir desde el hilo principal
                .deleteRealmIfMigrationNeeded()     // si cambias el modelo, borra la BD en vez de petar
                .build();
        Realm.setDefaultConfiguration(config);
    }

    private <T extends RealmObject> AtomicInteger getIdByTable(Realm realm, Class<T> anyClass) {
        RealmResults<T> results = realm.where(anyClass).findAll();
        if (results.size() > 0) {
            return new AtomicInteger(results.max("id").intValue());
        } else {
            return new AtomicInteger(0);
        }
    }
}
```

### 3.2 Registrarla en el `AndroidManifest.xml`

**Sin esto no se ejecuta nunca**, y la app peta con *"Call `Realm.init(Context)` before calling this method"*.

Añade `android:name` a la etiqueta `<application>`:

```xml
<application
    android:name=".app.MyApplication"
    android:allowBackup="true"
    ...
```

El `.` del principio significa "dentro del paquete de la app": `org.cuatrovientos.mymail.app.MyApplication`.

---

## Paso 4 — `MailRepository`

El repositorio es la **única clase que habla con Realm**. Las pantallas le piden los datos a él. Mismo patrón que `ViviendaRepository`:

| Método | Qué hace |
|---|---|
| constructor → `inicializarBaseDatos()` | Abre Realm y, **si está vacía**, mete los correos de prueba |
| `getMails()` | Todos los correos guardados en Realm |
| `getPorId(int)` | Un correo concreto |
| `cerrar()` | Cierra Realm. Hay que llamarlo cuando ya no se use |
| `getMailsIniciales()` | Convierte los datos de `Util` en correos **con id 1, 2, 3…** |

```java
package org.cuatrovientos.mymail.repositories;

import org.cuatrovientos.mymail.model.Mail;
import org.cuatrovientos.mymail.model.Util;

import java.util.ArrayList;
import java.util.List;

import io.realm.Realm;

public class MailRepository {
    private Realm realm;

    public MailRepository() {
        inicializarBaseDatos();
    }

    private void inicializarBaseDatos() {
        this.realm = Realm.getDefaultInstance();
        if (realm.where(Mail.class).count() == 0) {
            List<Mail> iniciales = getMailsIniciales();
            realm.executeTransaction(r -> r.insert(iniciales));
        }
    }

    public List<Mail> getMails() {
        return realm.where(Mail.class).findAll();
    }

    public Mail getPorId(int id) {
        return realm.where(Mail.class).equalTo("id", id).findFirst();
    }

    public void cerrar() {
        realm.close();
    }

    public List<Mail> getMailsIniciales() {
        List<Mail> iniciales = new ArrayList<>();
        int id = 1;
        for (Mail mail : Util.getDummyData()) {
            iniciales.add(new Mail(id++, mail.getSubject(), mail.getMessage(),
                    mail.getSenderName(), mail.getColor()));
        }
        return iniciales;
    }
}
```

Puntos clave:
- **`id++`**: sin él, todos los correos tendrían `id = 1`. Al insertar el segundo, Realm lanza *RealmPrimaryKeyConstraintException*.
- **`executeTransaction`**: en Realm, **toda escritura** tiene que ir dentro de una transacción.
- **`findAll()`** devuelve un `RealmResults`, que **es un `List`**. Por eso el adapter lo acepta sin cambios. Además es "vivo": si cambian los datos en Realm, la lista se actualiza.
- La siembra **solo ocurre si la BD está vacía**. Si los datos salen mal, porque una ejecución anterior falló o cambiaste colores, **desinstala la app** del emulador (o Ajustes → Apps → MyMail → Borrar datos) y vuelve a ejecutar.

---

## Paso 5 — Drawable del círculo

El enunciado pide que el círculo sea **un TextView**. El truco: un TextView cuadrado con un **fondo ovalado**.

**Crear a mano:** clic derecho en `res/drawable` → **New → Drawable Resource File** → File name `bg_circle` → Root element `shape` → OK. Sin asistente: vista Project → `res/drawable` → New → File → `bg_circle.xml`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <!-- El color real se pone desde el adapter con setBackgroundTintList -->
    <solid android:color="@android:color/darker_gray" />
</shape>
```

- `android:shape="oval"`: dibuja un óvalo. Si la vista es cuadrada, el óvalo es un círculo.
- `<solid>`: color de relleno. Es un gris "de relleno", porque cada correo tiene su color y se cambia desde Java (paso 7).

---

## Paso 6 — Layout de cada correo: `mail_list.xml`

Este layout es **una sola fila** de la lista. El RecyclerView lo infla una vez por cada correo visible.

### 6.1 Qué queremos

```
┌──────────────────────────────────────────────────┐  ← LinearLayout HORIZONTAL (raíz)
│ ┌────┐  ┌──────────────────────────────────────┐ │     padding 12dp
│ │ a  │  │ Presupuesto 2017            (1 línea)│ │  ← LinearLayout VERTICAL
│ │    │  │ Hola Alejandro, este es el           │ │     width 0dp + weight 1
│ └────┘  │ presupuesto para el año 2017 del…    │ │       → ocupa todo el resto
│  40dp   └──────────────────────────────────────┘ │
│  ↑ TextView con fondo bg_circle   ↑ cuerpo: 2 líneas máx + "…"
└──────────────────────────────────────────────────┘
```

### 6.2 Crear el archivo

Clic derecho en `res/layout` → **New → Layout Resource File** → File name `mail_list` → Root element `LinearLayout` → OK → pestaña **Code**.

### 6.3 Código

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:gravity="center_vertical"
    android:padding="12dp"
    android:background="?attr/selectableItemBackground">

    <!-- Círculo con la inicial -->
    <TextView
        android:id="@+id/tvInitials"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:background="@drawable/bg_circle"
        android:gravity="center"
        android:textColor="@android:color/white"
        android:textSize="16sp" />

    <!-- Asunto + cuerpo, ocupan el resto del ancho -->
    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:layout_marginStart="16dp"
        android:orientation="vertical">

        <TextView
            android:id="@+id/tvAsunto"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:maxLines="1"
            android:ellipsize="end"
            android:textColor="?android:attr/textColorSecondary"
            android:textSize="16sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/tvCuerpo"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:maxLines="2"
            android:ellipsize="end"
            android:textColor="?android:attr/textColorSecondary"
            android:textSize="13sp" />
    </LinearLayout>

</LinearLayout>
```

### 6.4 Explicación atributo a atributo

**Raíz (la fila entera):**

| Atributo | Por qué |
|---|---|
| `layout_width="match_parent"` | La fila ocupa todo el ancho de la lista |
| `layout_height="wrap_content"` | **Muy importante.** Si pones `match_parent`, **cada correo ocupa la pantalla entera** y solo ves uno |
| `orientation="horizontal"` | Círculo a la izquierda y textos a la derecha |
| `gravity="center_vertical"` | Centra verticalmente el círculo respecto a los textos |
| `padding="12dp"` | Aire alrededor del contenido de la fila |
| `background="?attr/selectableItemBackground"` | Efecto de onda al pulsar. Es un atributo del tema, por eso empieza por `?attr/` |

**Círculo `tvInitials`:**

| Atributo | Por qué |
|---|---|
| `layout_width="40dp"` y `layout_height="40dp"` | **Ancho = alto** → el óvalo del fondo es un círculo perfecto |
| `background="@drawable/bg_circle"` | El fondo redondo del paso 5 |
| `gravity="center"` | La letra centrada dentro del círculo |
| `textColor="@android:color/white"` | Letra blanca sobre el color |

**Contenedor de textos (LinearLayout vertical):**

| Atributo | Por qué |
|---|---|
| `layout_width="0dp"` + `layout_weight="1"` | Es el único hijo con peso, así que se queda **todo el ancho que sobra** tras el círculo. Si pusieras `match_parent`, los textos se saldrían por la derecha |
| `layout_marginStart="16dp"` | Separación entre el círculo y los textos |
| `orientation="vertical"` | Asunto arriba y cuerpo debajo |

**Textos: aquí se cumple el "recortar el contenido" del enunciado:**

| Atributo | Por qué |
|---|---|
| `maxLines="1"` (asunto) / `maxLines="2"` (cuerpo) | Como máximo esas líneas |
| `ellipsize="end"` | Si no cabe, corta y pone **"…"** al final |
| `textStyle="bold"` | Asunto en negrita |

---

## Paso 7 — `MailAdapter`

Paquete `adapters`. Es el patrón de siempre: un ViewHolder con `assignData` y una interfaz para el click.

```java
package org.cuatrovientos.mymail.adapters;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.cuatrovientos.mymail.R;
import org.cuatrovientos.mymail.model.Mail;

import java.util.List;

public class MailAdapter extends RecyclerView.Adapter<MailAdapter.MailHolder> {
    private List<Mail> mails;
    private MailAdapter.OnItemClickListener itemListener;

    public MailAdapter(List<Mail> mails, MailAdapter.OnItemClickListener listener) {
        this.mails = mails;
        this.itemListener = listener;
    }

    public void setMails(List<Mail> mails) {
        this.mails = mails;
        notifyDataSetChanged();
    }

    public static class MailHolder extends RecyclerView.ViewHolder {
        TextView tvInitials;
        TextView tvAsunto;
        TextView tvCuerpo;

        public MailHolder(@NonNull View itemView) {
            super(itemView);
            // Los ids son los de mail_list.xml
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvAsunto = itemView.findViewById(R.id.tvAsunto);
            tvCuerpo = itemView.findViewById(R.id.tvCuerpo);
        }

        public void assignData(Mail mail, final MailAdapter.OnItemClickListener onItemClickListener) {
            // Inicial del remitente
            String sender = mail.getSenderName();
            String initial = (sender == null || sender.isEmpty()) ? "?" : sender.substring(0, 1);
            tvInitials.setText(initial);

            // Colorea el círculo SIN perder la forma ovalada
            tvInitials.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor(mail.getColor())));

            tvAsunto.setText(mail.getSubject());
            tvCuerpo.setText(mail.getMessage());   // el recorte lo hace el XML

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onItemClickListener.onItemClick(mail);
                }
            });
        }
    }

    @NonNull
    @Override
    public MailAdapter.MailHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mail_list, parent, false);
        return new MailHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MailAdapter.MailHolder holder, int position) {
        holder.assignData(mails.get(position), itemListener);
    }

    @Override
    public int getItemCount() {
        return mails == null ? 0 : mails.size();
    }

    public interface OnItemClickListener {
        void onItemClick(Mail record);
        void onPictureClick(int position);   // no se usa; puedes quitarlo
    }
}
```

**¿Por qué `setBackgroundTintList` y no `setBackgroundColor`?** `setBackgroundColor` **sustituye** el fondo `bg_circle` por un rectángulo de color y pierdes el círculo. `setBackgroundTintList` **tiñe** el fondo que ya hay y mantiene su forma.

**¿Por qué `inflate(..., parent, false)`?** `parent` sirve para que Android lea bien el `layout_width` y `layout_height` de la fila. `false` significa "no lo añadas tú, ya lo hace el RecyclerView".

---

## Paso 8 — Fragment de la lista

### 8.1 Layout `fragment_mail_list.xml`

Clic derecho en `res/layout` → New → Layout Resource File → `fragment_mail_list` → Root element `LinearLayout`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    tools:context=".fragments.MailListFragment">

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerView"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        tools:listitem="@layout/mail_list" />

</LinearLayout>
```

- El fragment ocupa todo su hueco (`match_parent`), y la lista ocupa todo el fragment.
- `RecyclerView` no es una vista "básica" de Android, así que se escribe con **su paquete completo**: `androidx.recyclerview.widget.RecyclerView`.
- `tools:listitem="@layout/mail_list"`: en la vista previa del editor, la lista se rellena con filas de ejemplo usando tu `mail_list.xml`. Es solo para el editor.

### 8.2 `fragments/MailListFragment.java`

Paquete `fragments`. Crea la clase con **New → Java Class**, no con New → Fragment, que genera código sobrante.

Es **`DataFragment` de clase** con la lista dentro:
- `onAttach`: guarda la Activity como `callback`. Si la Activity no implementa la interfaz, lanza el error.
- `onCreateView`: infla el layout y configura el RecyclerView con los datos de Realm.
- `onDestroy`: cierra Realm.
- Interfaz `MailListener` al final.

```java
package org.cuatrovientos.mymail.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.cuatrovientos.mymail.R;
import org.cuatrovientos.mymail.adapters.MailAdapter;
import org.cuatrovientos.mymail.model.Mail;
import org.cuatrovientos.mymail.repositories.MailRepository;

import java.util.List;

public class MailListFragment extends Fragment {
    private MailRepository mailRepository;
    private MailListener callback;
    private RecyclerView recyclerView;
    private MailAdapter adapter;

    public MailListFragment() {
        // Required empty public constructor
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            callback = (MailListener) context;
        } catch (Exception e) {
            throw new ClassCastException(context.toString() + " debe implementar la interfaz MailListener");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mail_list, container, false);

        // 1. Datos desde Realm
        mailRepository = new MailRepository();
        List<Mail> mails = mailRepository.getMails();

        // 2. RecyclerView: en un fragment, view.findViewById y getContext()
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(
                new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));

        // 3. Adapter: el click se lo pasamos a la Activity
        adapter = new MailAdapter(mails, new MailAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Mail mail) {
                callback.sendMail(mail);
            }

            @Override
            public void onPictureClick(int position) {
            }
        });
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mailRepository.cerrar();
    }

    public interface MailListener {
        void sendMail(Mail mail);
    }
}
```

**Diferencias con hacerlo en una Activity:**
- En una Activity se hace `findViewById(...)` directamente. En un fragment se hace **`view.findViewById(...)`** sobre la vista que acabas de inflar.
- En una Activity, el contexto es `this`. En un fragment, es **`getContext()`**.
- `onCreateView` tiene que **devolver** la vista inflada (`return view;`).

---

## Paso 9 — Fragment del detalle

### 9.1 Qué queremos

```
┌─────────────────────────────────────────┐  ← LinearLayout VERTICAL (raíz), padding 16dp
│ ┌─────────────────────────────────────┐ │
│ │ Subject:  Presupuesto 2017          │ │  ← LinearLayout HORIZONTAL
│ └─────────────────────────────────────┘ │      [etiqueta fija][tvSubject]
│ ┌─────────────────────────────────────┐ │
│ │ From:  antonio@gmail.com            │ │  ← LinearLayout HORIZONTAL, marginTop 4dp
│ └─────────────────────────────────────┘ │      [etiqueta fija][tvFrom]
│                                         │  ← marginTop 24dp
│ Hola Alejandro, este es el presupuesto  │  ← tvMessage (sin límite de líneas)
│ para el año 2017 del que mencionaste…   │
└─────────────────────────────────────────┘
```

**Por qué dos TextView por línea:** uno con la etiqueta fija en negrita ("Subject: "), sin id porque no se toca desde Java, y otro con el valor, con id. Así solo la etiqueta va en negrita.

### 9.2 Layout `fragment_details.xml`

Clic derecho en `res/layout` → New → Layout Resource File → `fragment_details` → Root element `LinearLayout`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp"
    tools:context=".fragments.DetailsFragment">

    <!-- Línea 1: Subject -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Subject: "
            android:textStyle="bold"
            android:textSize="16sp" />

        <TextView
            android:id="@+id/tvSubject"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textSize="16sp" />
    </LinearLayout>

    <!-- Línea 2: From -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="4dp"
        android:orientation="horizontal">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="From: "
            android:textStyle="bold"
            android:textSize="16sp" />

        <TextView
            android:id="@+id/tvFrom"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textSize="16sp" />
    </LinearLayout>

    <!-- Mensaje completo (aquí NO se recorta: sin maxLines) -->
    <TextView
        android:id="@+id/tvMessage"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="24dp"
        android:textSize="14sp" />

</LinearLayout>
```

| Atributo | Por qué |
|---|---|
| Raíz `padding="16dp"` | Margen interior de toda la pantalla de detalle |
| Líneas `layout_height="wrap_content"` | Cada línea mide lo que su texto. Con `match_parent`, la primera línea se comería toda la pantalla |
| Etiquetas `wrap_content` | La etiqueta ocupa lo justo y el valor va pegado a continuación |
| `layout_marginTop` | Separación vertical entre bloques: 4dp entre Subject y From, 24dp antes del mensaje |
| `tvMessage` sin `maxLines` | En el detalle se ve **el texto completo** |

> Android Studio subrayará `android:text="Subject: "` con un aviso (*hardcoded string*). Es solo un aviso. Si quieres quitarlo, crea `<string name="subject">Subject: </string>` en `res/values/strings.xml` y usa `android:text="@string/subject"`.

### 9.3 `fragments/DetailsFragment.java`

Es **`DetailsFragment` de clase** con 3 TextView en vez de 1.

**¿Por qué recibe 3 Strings y no un `Mail`?** Porque en vertical los datos viajan en un `Intent`. Pasar Strings es igual que el `putExtra("data", data)` de clase, y un `RealmObject` no se puede meter en un Intent.

```java
package org.cuatrovientos.mymail.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import org.cuatrovientos.mymail.R;

public class DetailsFragment extends Fragment {
    private TextView tvSubject;
    private TextView tvFrom;
    private TextView tvMessage;

    public DetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details, container, false);
        tvSubject = view.findViewById(R.id.tvSubject);
        tvFrom = view.findViewById(R.id.tvFrom);
        tvMessage = view.findViewById(R.id.tvMessage);
        return view;
    }

    public void renderMail(String subject, String from, String message) {
        tvSubject.setText(subject);
        tvFrom.setText(from);
        tvMessage.setText(message);
    }
}
```

---

## Paso 10 — `activity_main.xml` (vertical)

Abre `res/layout/activity_main.xml` y **sustituye todo**. En vertical, la pantalla principal solo tiene **la lista**:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    tools:context=".activities.MainActivity">

    <fragment
        android:id="@+id/mailListFragment"
        android:name="org.cuatrovientos.mymail.fragments.MailListFragment"
        tools:layout="@layout/fragment_mail_list"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

</LinearLayout>
```

```
┌──────────────────────┐ ← LinearLayout id=main
│ ┌──────────────────┐ │
│ │ MailListFragment │ │ ← <fragment> match_parent
│ │  (la lista)      │ │
│ └──────────────────┘ │
└──────────────────────┘
```

- **`android:id="@+id/main"`** en la raíz: es obligatorio porque `MainActivity` hace `findViewById(R.id.main)` para aplicar los márgenes de las barras del sistema. Sin él, la app peta.
- **No hay `detailsFragment`.** Así, `setMultipanel()` lo busca, no lo encuentra y sabe que tiene que abrir otra Activity.

---

## Paso 11 — `DetailsActivity`

### 11.1 Layout `res/layout/activity_details.xml`

Una Activity cuyo único contenido es el `DetailsFragment`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".activities.DetailsActivity">

    <fragment
        android:id="@+id/detailsFragment"
        android:name="org.cuatrovientos.mymail.fragments.DetailsFragment"
        tools:layout="@layout/fragment_details"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

</LinearLayout>
```

- También lleva `id="@+id/main"`, por el mismo motivo de los insets.
- El fragment se llama `detailsFragment`. Es el **mismo id** que tendrá en `layout-land` (paso 13). No pasa nada porque están en layouts distintos.

### 11.2 `activities/DetailsActivity.java`

Recibe los 3 Strings del Intent y se los pasa al fragment:

```java
package org.cuatrovientos.mymail.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.cuatrovientos.mymail.R;
import org.cuatrovientos.mymail.fragments.DetailsFragment;

public class DetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_details);   // ← aquí se crea el DetailsFragment
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Bundle extras = getIntent().getExtras();
        String subject = extras.getString("subject");
        String from = extras.getString("from");
        String message = extras.getString("message");

        DetailsFragment detailsFragment = (DetailsFragment) getSupportFragmentManager()
                .findFragmentById(R.id.detailsFragment);
        detailsFragment.renderMail(subject, from, message);
    }
}
```

### 11.3 Manifest

Toda Activity tiene que estar en el manifest. Dentro de `<application>`, debajo de `MainActivity`:

```xml
<activity
    android:name=".activities.DetailsActivity"
    android:exported="false"
    android:windowSoftInputMode="adjustResize" />
```

`exported="false"`: solo la puede abrir tu propia app.

### Manifest completo de referencia

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <application
        android:name=".app.MyApplication"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MyMail">
        <activity
            android:name=".activities.MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <activity
            android:name=".activities.DetailsActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />
    </application>

</manifest>
```

---

## Paso 12 — `MainActivity`

Es **`MainActivity` de clase**: implementa la interfaz del fragment y decide con `isMultipanel` dónde mostrar el detalle.

```java
package org.cuatrovientos.mymail.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.cuatrovientos.mymail.R;
import org.cuatrovientos.mymail.fragments.DetailsFragment;
import org.cuatrovientos.mymail.fragments.MailListFragment;
import org.cuatrovientos.mymail.model.Mail;
import org.cuatrovientos.mymail.repositories.MailRepository;

public class MainActivity extends AppCompatActivity implements MailListFragment.MailListener {
    private boolean isMultipanel;
    private MailRepository mailRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);   // ← elige layout/ o layout-land/ solo
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mailRepository = new MailRepository();

        setMultipanel();
        if (isMultipanel) {
            // En horizontal, arrancamos mostrando el primer correo (como en la captura)
            sendMail(mailRepository.getPorId(1));
        }
    }

    @Override
    public void sendMail(Mail mail) {
        if (isMultipanel) {
            // Horizontal: el detalle está en esta misma pantalla
            DetailsFragment detailsFragment = (DetailsFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.detailsFragment);
            detailsFragment.renderMail(mail.getSubject(), mail.getSenderName(), mail.getMessage());
        } else {
            // Vertical: abrimos otra Activity
            Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
            intent.putExtra("subject", mail.getSubject());
            intent.putExtra("from", mail.getSenderName());
            intent.putExtra("message", mail.getMessage());
            startActivity(intent);
        }
    }

    public void setMultipanel() {
        // ¿El layout que se ha cargado tiene el fragment del detalle?
        isMultipanel = getSupportFragmentManager().findFragmentById(R.id.detailsFragment) != null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mailRepository.cerrar();
    }
}
```

- `setMultipanel()` **no mira si es tablet ni la orientación**: mira si el layout cargado tiene `detailsFragment`. Quien decide el layout es Android, a partir de la carpeta (`layout` o `layout-land`).
- Las claves `"subject"`, `"from"` y `"message"` tienen que escribirse **exactamente igual** aquí y en `DetailsActivity`.
- El repositorio se guarda en un campo y se cierra en `onDestroy`, igual que en Habitat. Si haces `new MailRepository()` suelto sin cerrarlo, esa conexión a Realm se queda abierta.

---

## Paso 13 — `layout-land/activity_main.xml` (dos paneles)

Este es el mismo concepto que el proyecto `Fragments`: **en horizontal se ven los dos paneles**.

### 13.1 Crear el archivo

Mira la sección [A.10](#a10-calificadores-layout-vs-layout-land). Resumen: clic derecho en `res` → **New → Android Resource File** → File name `activity_main` → Resource type **Layout** → Root element `LinearLayout` → qualifier **Orientation → Landscape** → OK.

> En `Fragments` también hay un `layout-xlarge-land/activity_main.xml`, pero está **vacío**. **No lo copies**: en una tablet grande en horizontal, Android elegiría ese layout vacío, no encontraría `R.id.main` y la app petaría.

### 13.2 Qué queremos

```
┌────────────────────────────────────────────────────────────┐ ← LinearLayout HORIZONTAL id=main
│ ┌──────────────────┐ │ ┌──────────────────────────────────┐│
│ │ MailListFragment │ │ │ DetailsFragment                  ││
│ │ width 0dp        │ │ │ width 0dp                        ││
│ │ weight 40        │ │ │ weight 60                        ││
│ └──────────────────┘ │ └──────────────────────────────────┘│
│                      ↑ View 1dp (línea separadora)         │
└────────────────────────────────────────────────────────────┘
```

### 13.3 Código

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="horizontal"
    tools:context=".activities.MainActivity">

    <fragment
        android:id="@+id/mailListFragment"
        android:name="org.cuatrovientos.mymail.fragments.MailListFragment"
        tools:layout="@layout/fragment_mail_list"
        android:layout_width="0dp"
        android:layout_height="match_parent"
        android:layout_weight="40" />

    <!-- Línea vertical separadora (opcional) -->
    <View
        android:layout_width="1dp"
        android:layout_height="match_parent"
        android:background="?android:attr/listDivider" />

    <fragment
        android:id="@+id/detailsFragment"
        android:name="org.cuatrovientos.mymail.fragments.DetailsFragment"
        tools:layout="@layout/fragment_details"
        android:layout_width="0dp"
        android:layout_height="match_parent"
        android:layout_weight="60" />

</LinearLayout>
```

### 13.4 Comparado con la versión vertical (paso 10)

| | `layout/activity_main.xml` | `layout-land/activity_main.xml` |
|---|---|---|
| `orientation` | `vertical` | **`horizontal`**: los paneles van uno al lado del otro |
| Fragment lista | `match_parent` | **`width 0dp` + `weight 40`** |
| Fragment detalle | — no existe — | **`width 0dp` + `weight 60`**, con `id="@+id/detailsFragment"` |
| id raíz `main` | Sí | **Sí, igual**, para que funcione `findViewById(R.id.main)` |
| id `mailListFragment` | Sí | **Sí, igual** |

- **`View` de 1dp:** una vista vacía con fondo `?android:attr/listDivider`, el mismo color que las líneas de la lista. Sirve de raya vertical. Tiene ancho fijo, así que no entra en el reparto de pesos.
- **No hay que tocar Java.** Al girar, Android recrea `MainActivity` con este layout, `setMultipanel()` encuentra `detailsFragment` y el click rellena el panel derecho en lugar de abrir otra pantalla.

---

## Paso 14 — Probar

1. **Primera vez con Realm:** si ya habías ejecutado la app con algún fallo, **desinstálala** del emulador antes. Mantén pulsado el icono → Desinstalar.
2. **Vertical:**
   - [ ] Sale la lista con círculos de colores y la inicial en blanco.
   - [ ] El asunto ocupa 1 línea y el cuerpo 2, con "…".
   - [ ] Al pulsar un correo se abre el detalle con Subject, From y el mensaje completo.
   - [ ] El botón atrás vuelve a la lista.
3. **Horizontal:** usa el botón de girar del emulador. Si no gira, baja la barra de notificaciones y activa *Auto-rotate*.
   - [ ] Lista a la izquierda (40 %) y detalle a la derecha (60 %), con el primer correo cargado.
   - [ ] Al pulsar otro correo cambia el panel derecho y **no** se abre otra pantalla.
4. **Persistencia:** cierra la app del todo y vuelve a abrirla.
   - [ ] Los colores de cada correo **son los mismos que antes**. Ahora vienen de Realm, no se generan otra vez.

---

## Paso 15 — (Opcional) Barra naranja

Las capturas tienen una barra naranja con "MyMail". Tu tema es `NoActionBar`, por eso no sale. Para ponerla, cambia `Base.Theme.MyMail` en **los dos** archivos, `res/values/themes.xml` y `res/values-night/themes.xml`:

```xml
<style name="Base.Theme.MyMail" parent="Theme.MaterialComponents.Light.DarkActionBar">
    <item name="colorPrimary">#FF5722</item>
    <item name="colorPrimaryVariant">#E64A19</item>
    <item name="colorOnPrimary">#FFFFFF</item>
</style>
```

- `DarkActionBar`: tema con barra superior y texto blanco.
- `colorPrimary`: color de la barra.
- `colorPrimaryVariant`: color de la barra de estado, la de la hora y la batería.

Si después aparece un hueco en blanco entre la barra y el contenido, es por el padding superior del `setOnApplyWindowInsetsListener`. En ese caso cambia `systemBars.top` por `0` en las dos Activities.

---

## Errores típicos

| Error / síntoma | Causa | Solución |
|---|---|---|
| `Call Realm.init(Context) before calling this method` | `MyApplication` no está en el manifest | `android:name=".app.MyApplication"` en `<application>` (paso 3.2) |
| `RealmPrimaryKeyConstraintException` | Varios correos con el mismo id | `id++` en `getMailsIniciales()` (paso 4) |
| `NullPointerException` en `mailRepository.getMails()` | No has hecho `new MailRepository()` | Paso 8.2 |
| Todos los círculos del mismo color, o cambian al reabrir | El constructor con id hace `Util.getRandomColor()` en vez de `this.color = color` | Paso 2.1. Después desinstala la app |
| Los datos no cambian aunque cambies el código de la siembra | La siembra solo se hace con la BD vacía | Desinstala la app o borra sus datos |
| `ClassCastException ... debe implementar la interfaz MailListener` | `MainActivity` no tiene `implements MailListFragment.MailListener` | Paso 12 |
| `Error inflating class fragment` | `android:name` del `<fragment>` mal escrito | Ruta completa: `org.cuatrovientos.mymail.fragments.XxxFragment` |
| `NullPointerException` en `findViewById(R.id.main)` | La raíz del layout no tiene `android:id="@+id/main"` | Añádelo en **todos** los `activity_*.xml` (también en `layout-land`) |
| `NullPointerException` en `detailsFragment.renderMail` | El `<fragment>` no tiene `id="@+id/detailsFragment"` | Revisa el id en `activity_details.xml` y en `layout-land` |
| Solo se ve un correo y ocupa toda la pantalla | Raíz de `mail_list.xml` con `layout_height="match_parent"` | Cámbialo a `wrap_content` |
| Los textos se salen por la derecha | El LinearLayout de los textos tiene `match_parent` en vez de `0dp` + `weight 1` | Paso 6 |
| El círculo sale cuadrado | Usas `setBackgroundColor` | Usa `setBackgroundTintList` (paso 7) |
| El círculo sale ovalado | Ancho ≠ alto | `40dp` y `40dp` |
| El reparto no es 40/60 | Los fragments tienen `match_parent` en vez de `0dp` | `layout_width="0dp"` en los dos |
| Detalle vacío en vertical | Las claves de `putExtra` y `getString` no coinciden | Mismas claves exactas |
| `ActivityNotFoundException` | `DetailsActivity` no está en el manifest | Paso 11.3 |
| En horizontal se abre otra pantalla | El layout no está en `layout-land/`, o el fragment derecho no tiene `id="@+id/detailsFragment"` | Paso 13 |
| Al girar no cambia nada | Rotación automática desactivada en el emulador | Activa *Auto-rotate* |

---

## Checklist final

**Gradle / Realm**
- [ ] AGP 8.9.1, Gradle 8.12, classpath de Realm 10.15.1, plugin `realm-android`
- [ ] `implementation(libs.recyclerview)` y `android.useAndroidX=true`
- [ ] `Mail` extiende `RealmObject`, con `@PrimaryKey`, constructor vacío y `getId()`
- [ ] El constructor con id usa `this.color = color`
- [ ] `MyApplication` registrada en el manifest
- [ ] `MailRepository` con `getMails`, `getPorId`, `cerrar` y `getMailsIniciales` (con `id++`)

**Lista**
- [ ] `bg_circle.xml` (shape oval)
- [ ] `mail_list.xml`: fila con `wrap_content`, círculo de 40×40, textos con `0dp` + weight 1, `maxLines` + `ellipsize`
- [ ] `MailAdapter` con `setBackgroundTintList`

**Fragments y Activities**
- [ ] `fragment_mail_list.xml` + `MailListFragment` (repositorio, callback, `onDestroy`)
- [ ] `fragment_details.xml` + `DetailsFragment.renderMail`
- [ ] `activity_main.xml` (vertical, solo la lista, id `main`)
- [ ] `activity_details.xml` + `DetailsActivity` + manifest
- [ ] `MainActivity` con `implements`, `sendMail`, `setMultipanel` y `onDestroy`
- [ ] `layout-land/activity_main.xml` (horizontal, 40/60, ids iguales)

**Pruebas**
- [ ] Vertical: lista → detalle → atrás
- [ ] Horizontal: dos paneles y el click actualiza la derecha
- [ ] Al reabrir, los colores se mantienen (Realm)

---

## Resumen: cómo funciona todo

Si tuvieras que explicar la app en 2 minutos, sería esto.

### 1. Al abrir la app

```
Android arranca la app
   └─► MyApplication.onCreate()          → Realm.init(): la BD queda lista
         └─► MainActivity.onCreate()
               └─► setContentView(R.layout.activity_main)
                     │  Android elige la carpeta según la orientación:
                     │    vertical   → layout/activity_main.xml       (solo la lista)
                     │    horizontal → layout-land/activity_main.xml  (lista + detalle)
                     └─► se crean los <fragment> del XML
                           └─► MailListFragment.onCreateView()
                                 └─► new MailRepository()
                                       └─► ¿BD vacía? → mete los 12 correos de Util (ids 1..12)
                                 └─► getMails() → RecyclerView + MailAdapter pintan la lista
```

### 2. Las 4 piezas y su trabajo

| Pieza | Su único trabajo | Analogía |
|---|---|---|
| **Realm** (`Mail` + `MailRepository`) | Guardar y dar los correos | El almacén |
| **Adapter** (`MailAdapter` + `mail_list.xml`) | Convertir cada `Mail` en una fila visible | La imprenta |
| **Fragments** (`MailListFragment`, `DetailsFragment`) | Trozos de pantalla reutilizables: la lista y el detalle | Piezas de LEGO |
| **Activities** (`MainActivity`, `DetailsActivity`) | Contener los fragments y decidir qué pasa al pulsar | El tablero donde encajas las piezas |

La idea clave de los fragments: **la lista y el detalle se programan una sola vez** y se colocan de forma distinta según la pantalla. En vertical, cada uno va en su Activity. En horizontal, los dos van juntos en la misma.

### 3. Al pulsar un correo

Los fragments **no se hablan entre ellos**. Todo pasa por la Activity, mediante interfaces:

```
fila pulsada
  → MailAdapter       avisa con  OnItemClickListener.onItemClick(mail)
  → MailListFragment  avisa con  callback.sendMail(mail)      (callback = la Activity, guardada en onAttach)
  → MainActivity.sendMail(mail) decide:

      ¿existe detailsFragment en el layout cargado?  (setMultipanel)
         SÍ (horizontal) → detailsFragment.renderMail(...)          → se actualiza el panel derecho
         NO (vertical)   → Intent con 3 extras → DetailsActivity
                                                   └─► detailsFragment.renderMail(...)
```

¿Por qué una interfaz? Porque así el fragment no necesita saber **qué** Activity lo contiene. Solo sabe que "alguien que implementa `MailListener`" recibirá el correo. Si la Activity no la implementa, `onAttach` lanza el error enseguida.

### 4. Los layouts en una frase cada uno

- **`mail_list.xml`**: una fila horizontal con un círculo de 40×40 y una columna de textos que ocupa el resto (`0dp` + `weight 1`). El texto se recorta con `maxLines` + `ellipsize`.
- **`fragment_mail_list.xml`**: un RecyclerView a pantalla completa.
- **`fragment_details.xml`**: una columna con "Subject:", "From:" y el mensaje. Cada etiqueta en negrita va junto a su valor.
- **`layout/activity_main.xml`**: solo el fragment de la lista.
- **`layout-land/activity_main.xml`**: los dos fragments en horizontal, repartidos 40/60 con `layout_weight`.
- **`activity_details.xml`**: solo el fragment del detalle.

### 5. Las 3 ideas que tienes que saber explicar

1. **Calificadores de recursos.** No hay ningún `if (esTablet)` en el código. Android elige `layout/` o `layout-land/` según la orientación, y el código solo comprueba **qué fragments hay** en el layout cargado.
2. **Comunicación Fragment → Activity con interfaz.** Es el mismo patrón que `DataFragment.DataListener` en el proyecto de clase.
3. **Realm como fuente de datos.** `MyApplication` lo inicializa, el repositorio siembra los datos la primera vez y luego solo los lee. Por eso los colores se mantienen al reabrir la app.
