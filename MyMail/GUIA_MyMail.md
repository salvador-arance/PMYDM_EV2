# Guía para terminar MyMail (patrón del proyecto `Fragments`)

Equivalencias con lo que hicisteis en clase:

| Proyecto `Fragments`        | MyMail (lo que vas a crear)                  |
|-----------------------------|----------------------------------------------|
| `DataFragment`              | `fragments/MailListFragment`                 |
| `DataFragment.DataListener` | `MailListFragment.MailListener`              |
| `sendData(String data)`     | `sendMail(Mail mail)`                        |
| `DetailsFragment`           | `fragments/DetailsFragment`                  |
| `renderData(String)`        | `renderMail(String, String, String)`         |
| `DetailsActivity`           | `activities/DetailsActivity`                 |
| `layout-land/activity_main` | `layout-land/activity_main` (tablet = horizontal) |

Estructura final del paquete `org.cuatrovientos.mymail`:

```
activities/  MainActivity, DetailsActivity
adapters/    MailAdapter
fragments/   MailListFragment, DetailsFragment     <- carpeta nueva
model/       Mail, Util
app/, repositories/  (Realm, no se usa, ver paso 9)
```

Orden recomendado: 0 → 1 → 2 → 3 → 4 → 5 → 6 → 7 → **probar en móvil** → 8 → **probar en horizontal** → 9 (opcional).

---

## Paso 0 — Borrar `ViviendaAdapter.java`

Borra `app/src/main/java/org/cuatrovientos/mymail/adapters/ViviendaAdapter.java`.
Es del proyecto Habitat (`package com.salvaarance.habitat`) y no compila aquí.

Haz **Build → Rebuild Project** y comprueba que compila antes de seguir.

---

## Paso 1 — Layout del fragment de la lista

Crea `res/layout/fragment_mail_list.xml` (clic derecho en `layout` → New → Layout Resource File).
Es simplemente el RecyclerView que ahora tienes en `activity_main.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".fragments.MailListFragment">

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerView"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        tools:listitem="@layout/mail_list" />

</FrameLayout>
```

---

## Paso 2 — `MailListFragment` (como `DataFragment`)

Crea el paquete `fragments` y dentro la clase `MailListFragment`.
Fíjate en que es **lo mismo que `DataFragment`**: `onAttach` con el cast del callback, `onCreateView` que infla y configura, y la interfaz al final. El código del RecyclerView es el que ahora tienes en `MainActivity`, cambiando `this` por `getContext()` y `findViewById` por `view.findViewById`.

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
import org.cuatrovientos.mymail.model.Util;

import java.util.List;

public class MailListFragment extends Fragment {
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

        List<Mail> mails = Util.getDummyData();

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(
                new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));

        adapter = new MailAdapter(mails, new MailAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Mail mail) {
                // Antes era un Toast: ahora se lo mandamos a la Activity
                callback.sendMail(mail);
            }

            @Override
            public void onPictureClick(int position) {
            }
        });
        recyclerView.setAdapter(adapter);

        return view;
    }

    public interface MailListener {
        void sendMail(Mail mail);
    }
}
```

---

## Paso 3 — Layout del detalle

Crea `res/layout/fragment_details.xml`. Reproduce la captura: **Subject:** y **From:** en negrita, y debajo el mensaje.

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp"
    tools:context=".fragments.DetailsFragment">

    <!-- Subject: ... -->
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

    <!-- From: ... -->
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

    <!-- Mensaje completo (aquí NO se recorta) -->
    <TextView
        android:id="@+id/tvMessage"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="24dp"
        android:textSize="14sp" />

</LinearLayout>
```

---

## Paso 4 — `DetailsFragment` (como `DetailsFragment`)

En `fragments/DetailsFragment.java`. Es igual que el de clase, pero con 3 TextView en vez de 1.

> **¿Por qué 3 Strings y no el objeto `Mail`?** Porque `Mail` extiende `RealmObject` y no se puede meter fácilmente en un `Intent`. Con Strings es igual que el `putExtra("data", data)` de clase.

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

## Paso 5 — `DetailsActivity` (como `DetailsActivity`)

### 5.1 Layout `res/layout/activity_details.xml`

Igual que el de clase, solo cambia el `android:name` (**ruta completa** al fragment):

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

### 5.2 Clase `activities/DetailsActivity.java`

Puedes crearla con New → Activity → Empty Views Activity (así se añade sola al manifest), o a mano:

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
        setContentView(R.layout.activity_details);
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

### 5.3 Manifest

Si la creaste a mano, añade dentro de `<application>`, debajo de la `MainActivity`:

```xml
<activity
    android:name=".activities.DetailsActivity"
    android:exported="false"
    android:windowSoftInputMode="adjustResize" />
```

---

## Paso 6 — `activity_main.xml` (móvil)

Sustituye **todo** el contenido de `res/layout/activity_main.xml`. Ya no tiene el RecyclerView, sino el fragment de la lista (igual que el `activity_main` de clase):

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

---

## Paso 7 — `MainActivity` (como `MainActivity` de clase)

Sustituye la clase. Quita todo lo del RecyclerView (ya está en el fragment), implementa la interfaz y copia la lógica de `isMultipanel`:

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

public class MainActivity extends AppCompatActivity implements MailListFragment.MailListener {
    private boolean isMultipanel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setMultipanel();
    }

    @Override
    public void sendMail(Mail mail) {
        if (isMultipanel) {
            // Tablet: el detalle está en esta misma pantalla
            DetailsFragment detailsFragment = (DetailsFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.detailsFragment);
            detailsFragment.renderMail(mail.getSubject(), mail.getSenderName(), mail.getMessage());
        } else {
            // Móvil: abrimos otra Activity
            Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
            intent.putExtra("subject", mail.getSubject());
            intent.putExtra("from", mail.getSenderName());
            intent.putExtra("message", mail.getMessage());
            startActivity(intent);
        }
    }

    public void setMultipanel() {
        isMultipanel = getSupportFragmentManager().findFragmentById(R.id.detailsFragment) != null;
    }
}
```

> Las claves `"subject"`, `"from"` y `"message"` tienen que escribirse **exactamente igual** aquí y en `DetailsActivity`.

### ✅ Prueba en móvil

Ejecuta en un emulador de móvil (por ejemplo, Pixel):
- Aparece la lista con los círculos de colores.
- Al pulsar un correo se abre el detalle con Subject, From y el mensaje completo.
- El botón atrás vuelve a la lista.

---

## Paso 8 — Layout de tablet (40 / 60)

Igual que en el proyecto `Fragments`: la "tablet" es **la pantalla en horizontal**. Los dos paneles van en `layout-land`, y Android usa ese layout automáticamente cuando el dispositivo está en apaisado.

1. Clic derecho en `res` → New → Android Resource File.
2. File name: `activity_main`. Resource type: Layout.
3. En *Available qualifiers* elige **Orientation** → `Landscape` → OK.
   Esto crea `res/layout-land/activity_main.xml`.

> En `Fragments` también hay un `layout-xlarge-land/activity_main.xml`, pero está **vacío** (un ConstraintLayout sin nada). **No lo copies**: en una tablet grande en horizontal Android elegiría ese layout vacío, no encontraría `R.id.main` y la app petaría.

Contenido. Es el `layout-land` de clase, pero con pesos **40 y 60** y `layout_width="0dp"` (con pesos el ancho tiene que ser 0dp para que el reparto sea exacto):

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

**No hay que tocar código Java:** `setMultipanel()` encuentra `R.id.detailsFragment` en este layout y ya no abre `DetailsActivity`.

### (Opcional) Mostrar el primer correo al abrir en tablet

En la captura de tablet aparece el primer correo ya cargado a la derecha. Si lo quieres igual, añade al final de `onCreate` de `MainActivity`:

```java
if (isMultipanel) {
    sendMail(Util.getDummyData().get(0));
}
```

(Importa `org.cuatrovientos.mymail.model.Util`.)

### ✅ Prueba en tablet

Ejecuta en cualquier emulador (móvil o tablet) y **gíralo a horizontal** con el botón de rotar del emulador:
- La lista ocupa un 40 % a la izquierda y el detalle un 60 % a la derecha.
- Al pulsar un correo cambia el panel derecho y **no** se abre otra pantalla.
- Al volver a vertical se ve solo la lista, y al pulsar un correo se abre `DetailsActivity`.

> Si al girar no cambia nada, activa la rotación automática en el emulador (desliza la barra de notificaciones → *Auto-rotate*).

---

## Paso 9 — Estética y Realm (opcional)

### Barra naranja con "MyMail"

Tu tema es `NoActionBar` y por eso no sale la barra. Para que se parezca a las capturas, cambia el `parent` de `Base.Theme.MyMail` en **los dos** ficheros (`values/themes.xml` y `values-night/themes.xml`):

```xml
<style name="Base.Theme.MyMail" parent="Theme.MaterialComponents.Light.DarkActionBar">
    <item name="colorPrimary">#FF5722</item>
    <item name="colorPrimaryVariant">#E64A19</item>
    <item name="colorOnPrimary">#FFFFFF</item>
</style>
```

Si al ejecutar ves un hueco blanco entre la barra y la lista, es por el padding superior del `setOnApplyWindowInsetsListener`. En ese caso pon `0` en lugar de `systemBars.top` en las dos Activities.

### Realm

El enunciado no lo pide y ahora mismo no se usa (`MyApplication` no está en el manifest y nadie llama a `MailRepository`). **Puedes dejarlo así.** Si algún día lo usas, antes tienes que arreglar dos fallos:
- En `MailRepository.getMails()` falta `id++` dentro del `for`. Ahora mismo todos los correos tienen id 1 y al insertarlos peta por clave primaria repetida.
- El constructor `Mail(int id, ..., String color)` hace `this.color = Util.getRandomColor();` en vez de `this.color = color;`.

---

## Errores típicos y qué significan

| Error | Causa |
|-------|-------|
| `ClassCastException ... debe implementar la interfaz MailListener` | `MainActivity` no tiene `implements MailListFragment.MailListener`. |
| `Error inflating class fragment` | El `android:name` del `<fragment>` está mal. Tiene que ser la ruta completa: `org.cuatrovientos.mymail.fragments.XxxFragment`. |
| `NullPointerException` en `detailsFragment.renderMail` (DetailsActivity) | El `id` del `<fragment>` en `activity_details.xml` no es `detailsFragment`. |
| El detalle sale vacío en móvil | Las claves de `putExtra` / `getString` no coinciden. |
| `ActivityNotFoundException` | No has registrado `DetailsActivity` en el manifest. |
| En tablet se abre otra pantalla en vez de usar la derecha | El layout de dos paneles no está en `layout-land/`, el emulador no está en horizontal, o el fragment derecho no tiene `id="@+id/detailsFragment"`. |

## Checklist final

- [ ] `ViviendaAdapter.java` borrado
- [ ] `fragment_mail_list.xml` + `MailListFragment`
- [ ] `fragment_details.xml` + `DetailsFragment`
- [ ] `activity_details.xml` + `DetailsActivity` + manifest
- [ ] `activity_main.xml` con el fragment de la lista
- [ ] `MainActivity` con `implements`, `sendMail` y `setMultipanel`
- [ ] Probado en móvil: lista → detalle → atrás
- [ ] `layout-land/activity_main.xml` con pesos 40/60
- [ ] Probado en horizontal: dos paneles, el click actualiza la derecha
- [ ] (Opcional) Barra naranja y primer correo cargado en tablet
