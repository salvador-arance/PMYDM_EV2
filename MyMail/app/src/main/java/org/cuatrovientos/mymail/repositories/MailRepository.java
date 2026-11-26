package org.cuatrovientos.mymail.repositories;
import org.cuatrovientos.mymail.R;
import org.cuatrovientos.mymail.model.Mail;
import org.cuatrovientos.mymail.model.Util;

import java.util.ArrayList;
import java.util.List;

import io.realm.Realm;
import io.realm.RealmResults;
public class MailRepository {
    private Realm realm;

    public MailRepository() {inicializarBaseDatos();};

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
