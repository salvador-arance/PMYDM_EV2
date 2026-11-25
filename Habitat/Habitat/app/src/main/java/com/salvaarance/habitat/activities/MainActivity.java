package com.salvaarance.habitat.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.salvaarance.habitat.R;
import com.salvaarance.habitat.adapters.ViviendaAdapter;
import com.salvaarance.habitat.model.Vivienda;
import com.salvaarance.habitat.repositories.ViviendaRepository;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ViviendaRepository viviendaRepository;
    private RecyclerView recyclerView;
    private ViviendaAdapter viviendaAdapter;
    private ChipGroup chipGroupFiltro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viviendaRepository = new ViviendaRepository();

        recyclerView = findViewById(R.id.recyclerId);

        viviendaAdapter = new ViviendaAdapter(viviendaRepository.getTodas(), new ViviendaAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Vivienda vivienda) {
                Intent intent = new Intent(MainActivity.this, DetalleViviendaActivity.class);
                intent.putExtra("id", vivienda.getId());
                startActivity(intent);
            }
        });
        recyclerView.setAdapter(viviendaAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        chipGroupFiltro = findViewById(R.id.chipGroupFiltro);
        chipGroupFiltro.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull ChipGroup group, @NonNull List<Integer> checkedIds) {
                filtrar(checkedIds.get(0));
            }
        });
    }

    private void filtrar(int chipId) {
        if (chipId == R.id.chipAlquileres) {
            viviendaAdapter.setViviendas(viviendaRepository.getAlquileres());
        } else if (chipId == R.id.chipCompras) {
            viviendaAdapter.setViviendas(viviendaRepository.getCompras());
        } else {
            viviendaAdapter.setViviendas(viviendaRepository.getTodas());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        viviendaRepository.cerrar();
    }
}
