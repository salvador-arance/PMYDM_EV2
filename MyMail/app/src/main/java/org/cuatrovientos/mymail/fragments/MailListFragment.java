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
import org.cuatrovientos.mymail.repositories.MailRepository;

import java.util.List;

import io.realm.Realm;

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

        mailRepository = new MailRepository();
        List<Mail> mails = mailRepository.getMails();

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(
                new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));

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

    public interface MailListener {
        void sendMail(Mail mail);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mailRepository.cerrar();
    }
}