package com.example.banking_app_y3s2.views.adapter;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.banking_app_y3s2.R;
import com.example.banking_app_y3s2.views.bottomsheet.TranDetailBottomSheet;
import com.example.banking_app_y3s2.models.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder>{
    private List<Transaction> transactionList;

    //constructor
    public TransactionAdapter(List<Transaction> transactionList){
        this.transactionList = transactionList;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //inflate the view
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction_history,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Transaction transaction = transactionList.get(position);

        //transaction date (short one for the row, full one for the detail sheet)
        String shortDate = "";
        String fullDate = "";
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault());
            inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date date = inputFormat.parse(transaction.getCreatedAt());

            shortDate = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(date);
            fullDate = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }
        holder.dateTv.setText(shortDate);
        String sheetDate = fullDate;

        boolean outgoing = "outgoing".equals(transaction.getDirection());
        Context context = holder.itemView.getContext();

        //the other person
        String name = outgoing ? transaction.getReceiver() : transaction.getSender();
        holder.directionTv.setText(outgoing ? R.string.sent_to : R.string.received_from);
        holder.fromTv.setText(name);

        //avatar with first letter of the name
        boolean hasName = name != null && !name.trim().isEmpty();
        holder.avatarTv.setText(hasName ? name.trim().substring(0, 1).toUpperCase() : "?");
        holder.avatarTv.setTextColor(ContextCompat.getColor(context, outgoing ? R.color.txn_out : R.color.txn_in));
        holder.avatarTv.setBackgroundResource(outgoing ? R.drawable.bg_txn_avatar_out : R.drawable.bg_txn_avatar_in);

        //direction badge
        holder.directionIv.setImageResource(outgoing ? R.drawable.ic_txn_out : R.drawable.ic_txn_in);
        holder.directionIv.setBackgroundResource(outgoing ? R.drawable.bg_txn_badge_out : R.drawable.bg_txn_badge_in);

        //amount (only received money is green)
        holder.amountTv.setText((outgoing ? "-$" : "+$") + String.format("%.2f", transaction.getAmount()));
        holder.amountTv.setTextColor(ContextCompat.getColor(context, outgoing ? R.color.textColor : R.color.txn_in));


        //on click item
        holder.itemView.setOnClickListener(view -> {

            TranDetailBottomSheet sheet = new TranDetailBottomSheet();

            //container that holds data
            Bundle bundle = new Bundle();


            //pack data into a bundle
            bundle.putString("date", sheetDate);
            bundle.putString("amount", "$" + String.format("%.2f", transaction.getAmount()));
            bundle.putString("sender", transaction.getSender());
            bundle.putString("receiver", transaction.getReceiver());
            bundle.putString("remark", transaction.getRemark());
            bundle.putString("senderAcc", transaction.getSenderAcc());
            bundle.putString("receiverAcc", transaction.getTargetAccountNumber());
            bundle.putString("refId", transaction.getRefCode());
            bundle.putString("direction", transaction.getDirection());
            bundle.putString("transactionType", transaction.getTransactionType());

            //send to bottom sheet
            sheet.setArguments(bundle);
            sheet.show(
                    ((AppCompatActivity) holder.itemView.getContext()).getSupportFragmentManager(), "TranDetailBottomSheet");


        });


    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        //initialize the views item
        TextView fromTv;
        TextView amountTv;
        TextView dateTv;
        TextView directionTv;
        TextView avatarTv;
        ImageView directionIv;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            fromTv = itemView.findViewById(R.id.from_tv);
            amountTv = itemView.findViewById(R.id.amount_txt);
            dateTv = itemView.findViewById(R.id.tran_date_txt);
            directionTv = itemView.findViewById(R.id.direction_tv);
            avatarTv = itemView.findViewById(R.id.avatar_tv);
            directionIv = itemView.findViewById(R.id.direction_iv);
        }
    }

}

