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
import org.cuatrovientos.mymail.model.Util;
import org.cuatrovientos.mymail.repositories.MailRepository;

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
        if (isMultipanel) {
            sendMail(new MailRepository().getPorId(1));
        }
    }

    @Override
    public void sendMail(Mail mail) {
        if (isMultipanel) {
            DetailsFragment detailsFragment = (DetailsFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.detailsFragment);
            detailsFragment.renderMail(mail.getSubject(), mail.getSenderName(), mail.getMessage());
        } else {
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