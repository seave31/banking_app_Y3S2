package com.example.banking_app_y3s2.views.fragment;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.OvershootInterpolator;

import com.example.banking_app_y3s2.R;
import com.example.banking_app_y3s2.databinding.FragmentQrDialogBinding;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.EnumMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link QrDialogFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class QrDialogFragment extends DialogFragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final int FINDER_SIZE = 7; //the corner squares are always 7x7 cells
    private FragmentQrDialogBinding binding;
    private ObjectAnimator frameAnimator;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public QrDialogFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment QrDialogFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static QrDialogFragment newInstance(String param1, String param2) {
        QrDialogFragment fragment = new QrDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentQrDialogBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        view.setClipToOutline(true); //header follows the rounded corners

        binding.closeIv.setOnClickListener(v -> dismiss());

        try {
            //get data from bundle
            String jsonStr = getArguments().getString("data");

            //get data
            JSONObject jsonObject = new JSONObject(jsonStr); //put data inside to read
            String accountNumber = jsonObject.getString("account_number");
            String username = jsonObject.getString("username");

            //show acc name and number in ui
            binding.userAccNameTv.setText(username);
            binding.qrAccNumberTv.setText(accountNumber);
            if (!username.isEmpty()) {
                binding.qrBadgeTv.setText(String.valueOf(username.charAt(0)));
            }

            //put data(in the form of json) into qr code
            JSONObject qrObject = new JSONObject();
            qrObject.put("account_number", accountNumber);
            qrObject.put("username", username);

            //convert json data to string
            String qrData = qrObject.toString();

            //call the function to generate qr code
            Bitmap bitmap = generateQRCode(qrData);
            binding.qrIv.setImageBitmap(bitmap);
        }catch (JSONException e){
            e.printStackTrace();
        }

        startAnimations();

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog() != null ? getDialog().getWindow() : null;
        if (window == null) return;

        //transparent window so the rounded card corners are visible
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        //90% of the screen, but not too wide on tablets
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int width = Math.min((int) (metrics.widthPixels * 0.9f), (int) (360 * metrics.density));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Override
    public void onDestroyView() {
        if (frameAnimator != null) {
            frameAnimator.cancel();
            frameAnimator = null;
        }
        binding = null;
        super.onDestroyView();
    }

    private void startAnimations() {
        //qr code pops in
        binding.qrPanel.setAlpha(0f);
        binding.qrPanel.setScaleX(0.85f);
        binding.qrPanel.setScaleY(0.85f);
        binding.qrPanel.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(100).setDuration(350)
                .setInterpolator(new OvershootInterpolator()).start();

        //corner brackets slowly pulse (the code itself stays still so it is easy to scan)
        frameAnimator = ObjectAnimator.ofFloat(binding.qrFrameIv, View.ALPHA, 1f, 0.35f);
        frameAnimator.setDuration(1200);
        frameAnimator.setRepeatCount(ValueAnimator.INFINITE);
        frameAnimator.setRepeatMode(ValueAnimator.REVERSE);
        frameAnimator.start();
    }

    //generate qr code with round dots
    private Bitmap generateQRCode(String qrData) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            //high error correction, because the badge covers the center
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            //needed for names that are not in latin letters (ex: khmer)
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            //the white panel around the image is the margin
            hints.put(EncodeHintType.MARGIN, 0);

            //This converts text → QR structure (1 cell = 1 dot)
            BitMatrix matrix = new QRCodeWriter().encode(qrData, BarcodeFormat.QR_CODE, 0, 0, hints);

            int count = matrix.getWidth();
            int cell = 16; //pixels per dot
            Bitmap bmp = Bitmap.createBitmap(count * cell, count * cell, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            canvas.drawColor(Color.WHITE);

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            int dark = ContextCompat.getColor(requireContext(), R.color.brand_bg_top);
            paint.setColor(dark);

            for (int x = 0; x < count; x++) {
                for (int y = 0; y < count; y++) {
                    if (matrix.get(x, y) && !isFinder(x, y, count)) {
                        canvas.drawCircle((x + 0.5f) * cell, (y + 0.5f) * cell, cell * 0.48f, paint);
                    }
                }
            }

            //3 big corner squares, drawn rounded
            drawFinder(canvas, paint, dark, 0, 0, cell);
            drawFinder(canvas, paint, dark, count - FINDER_SIZE, 0, cell);
            drawFinder(canvas, paint, dark, 0, count - FINDER_SIZE, cell);

            return bmp;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //is this cell part of one of the 3 corner squares?
    private boolean isFinder(int x, int y, int count) {
        boolean left = x < FINDER_SIZE;
        boolean right = x >= count - FINDER_SIZE;
        boolean top = y < FINDER_SIZE;
        boolean bottom = y >= count - FINDER_SIZE;
        return (left && top) || (right && top) || (left && bottom);
    }

    private void drawFinder(Canvas canvas, Paint paint, int dark, int x, int y, int cell) {
        drawRoundSquare(canvas, paint, dark, x, y, 7, 2f, cell);
        drawRoundSquare(canvas, paint, Color.WHITE, x + 1, y + 1, 5, 1.3f, cell);
        drawRoundSquare(canvas, paint, dark, x + 2, y + 2, 3, 0.9f, cell);
    }

    //position, size and radius are in cells
    private void drawRoundSquare(Canvas canvas, Paint paint, int color, int x, int y, int size, float radius, int cell) {
        paint.setColor(color);
        canvas.drawRoundRect(x * cell, y * cell, (x + size) * cell, (y + size) * cell,
                radius * cell, radius * cell, paint);
    }
}
