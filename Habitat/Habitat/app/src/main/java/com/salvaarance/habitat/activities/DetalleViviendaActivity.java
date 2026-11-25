package com.salvaarance.habitat.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.salvaarance.habitat.R;
import com.salvaarance.habitat.model.Vivienda;
import com.salvaarance.habitat.repositories.ViviendaRepository;

public class DetalleViviendaActivity extends AppCompatActivity {

    private ViviendaRepository viviendaRepository;
    private Vivienda vivienda;
    private MaterialToolbar toolbarDetalle;
    private ImageView ivImagen;
    private TextView tvTitulo;
    private TextView tvPrecio;
    private TextView tvUbicacion;
    private TextView tvCaracteristicas;
    private TextView tvDescripcion;
    private Button btnLlamar;
    private Button btnUbicacion;
    private Button btnCompartir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_vivienda);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detalle), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viviendaRepository = new ViviendaRepository();
        vivienda = viviendaRepository.getPorId(getIntent().getIntExtra("id", 0));

        toolbarDetalle = findViewById(R.id.toolbarDetalle);
        ivImagen = findViewById(R.id.ivImagen);
        tvTitulo = findViewById(R.id.tvTitulo);
        tvPrecio = findViewById(R.id.tvPrecio);
        tvUbicacion = findViewById(R.id.tvUbicacion);
        tvCaracteristicas = findViewById(R.id.tvCaracteristicas);
        tvDescripcion = findViewById(R.id.tvDescripcion);
        btnLlamar = findViewById(R.id.btnLlamar);
        btnUbicacion = findViewById(R.id.btnUbicacion);
        btnCompartir = findViewById(R.id.btnCompartir);

        ivImagen.setImageResource(vivienda.getImagenDrawableId());
        tvTitulo.setText(vivienda.getTitulo());
        tvPrecio.setText(vivienda.getPrecioFormateado());
        tvUbicacion.setText("📍" + vivienda.getCiudad() + ", " + vivienda.getDireccion());
        tvCaracteristicas.setText(vivienda.getHabitaciones() + " hab · " + vivienda.getM2() + " m2");
        tvDescripcion.setText(vivienda.getDescripcion());

        toolbarDetalle.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnLlamar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentLlamar = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + vivienda.getTelefono()));
                startActivity(intentLlamar);
            }
        });

        btnUbicacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String coordenadas = vivienda.getLatitud() + "," + vivienda.getLongitud();
                Intent intentMapa = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + coordenadas + "?q=" + coordenadas));
                startActivity(intentMapa);
            }
        });

        btnCompartir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ficha = vivienda.getTitulo() + "\n"
                        + vivienda.getPrecioFormateado() + "\n"
                        + vivienda.getCiudad() + ", " + vivienda.getDireccion() + "\n"
                        + vivienda.getHabitaciones() + " hab · " + vivienda.getM2() + " m2\n"
                        + vivienda.getDescripcion() + "\n"
                        + "Tel: " + vivienda.getTelefono();
                Intent intentCompartir = new Intent(Intent.ACTION_SEND);
                intentCompartir.setType("text/plain");
                intentCompartir.putExtra(Intent.EXTRA_TEXT, ficha);
                startActivity(Intent.createChooser(intentCompartir, getString(R.string.compartir_ficha)));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        viviendaRepository.cerrar();
    }
}
