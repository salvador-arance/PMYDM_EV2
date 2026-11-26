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
        TextView tvSubject;
        TextView tvMessage;

        public MailHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvMessage = itemView.findViewById(R.id.tvMessage);
        }

        public void assignData(Mail mail, final MailAdapter.OnItemClickListener onItemClickListener) {
            String sender = mail.getSenderName();
            String initial = sender.substring(0, 1);
            tvInitials.setText(initial);
            tvInitials.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor(mail.getColor())));
            tvSubject.setText(mail.getSubject());
            tvMessage.setText(mail.getMessage());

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
        void onPictureClick(int position);
    }
}
