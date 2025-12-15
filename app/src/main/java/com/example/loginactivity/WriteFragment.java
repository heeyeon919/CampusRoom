package com.example.loginactivity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.*;

// Firebase
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class WriteFragment extends Fragment {

    enum Screen { FORM, PHOTO, DONE }
    private Screen current = Screen.FORM;

    private View root;

    private View topBar;
    private ImageView btnBack;
    private TextView tvTitle;

    private View formRoot, photoRoot, doneRoot;

    private LinearLayout sec1Body, sec2Body, sec3Body, sec4Body, sec5Body, sec6Body, sec7Body;
    private ImageButton sec1Toggle, sec2Toggle, sec3Toggle, sec4Toggle, sec5Toggle, sec6Toggle, sec7Toggle;

    private RadioGroup rgOwnerType, rgCampus, rgCampusDistance, rgSizeUnit, rgRoomType, rgRoomStructure, rgContractType, rgMoveIn;
    private EditText etAddress, etAddressDetail, etRoomSize, etDeposit, etMonthly, etMgmtFee, etOneLine;
    private ImageButton btnSearchAddress;
    private CheckBox cbDepositAdjustable, cbPet, cbHasuk, cbDuplex, cbRooftop, cbAbove3F, cbElevator;
    private RadioButton rbPick;
    private DatePicker datePickerMoveIn;
    private Button btnNextFromForm;

    private Button btnAddPhoto, btnSubmit;

    private RecyclerView rvPhotoThumbs;
    private PhotoThumbAdapter photoThumbAdapter;
    private final ArrayList<String> pendingDeleteRemoteUrls = new ArrayList<>();

    private EditText etIntro;
    private Button btnConfirmDone;

    private ActivityResultLauncher<Intent> addressLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    private Uri cameraImageUri;
    private boolean isEditMode = false;
    private String editListingId = null;

    public String ownerUid; // Firestore Rules에서 사용하는 작성자 uid

    // draft
    static class ListingDraft implements Serializable {
        String ownerType, address, addressDetail, roomSizeUnit, roomSize, contractType;
        String deposit, monthly, mgmtFee, moveInType, moveInDate, oneLine, intro;
        boolean depositAdjustable;
        String campus, campusDistance, roomType, roomStructure;
        List<String> extraOptions = new ArrayList<>();
        List<String> photos = new ArrayList<>();
        String zipNo;
    }
    private final ListingDraft draft = new ListingDraft();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        root = inflater.inflate(R.layout.fragment_write, container, false);

        bindViews(root);

        if (getArguments() != null) {
            editListingId = getArguments().getString("editListingId");
            isEditMode = (editListingId != null && !editListingId.isEmpty());
        }

        //타이틀/버튼 텍스트 세팅
        if (tvTitle != null) {
            tvTitle.setText(isEditMode ? "게시글 수정하기" : "방 게시하기");
        }
        if (isEditMode) {
            if (btnSubmit != null) btnSubmit.setText("수정하기");
            if (btnConfirmDone != null) btnConfirmDone.setText("수정 완료");
        }

        setupThumbRecycler();       //사진 썸네일 RecyclerView 세팅
        setupResultLaunchers();
        setupAccordion();
        setupFormEvents();
        setupPhotoEvents();
        setupDoneEvents();

        if (isEditMode) {
            loadListingForEdit(editListingId);
        }

        go(Screen.FORM);
        return root;
    }

    private void bindViews(View v) {
        topBar = v.findViewById(R.id.topBar);
        btnBack = v.findViewById(R.id.btnBack);
        tvTitle = v.findViewById(R.id.tvTitle);

        formRoot = v.findViewById(R.id.formRoot);
        photoRoot = v.findViewById(R.id.photoRoot);
        doneRoot = v.findViewById(R.id.doneRoot);

        sec1Toggle = v.findViewById(R.id.sec1Toggle); sec1Body = v.findViewById(R.id.sec1Body);
        sec2Toggle = v.findViewById(R.id.sec2Toggle); sec2Body = v.findViewById(R.id.sec2Body);
        sec3Toggle = v.findViewById(R.id.sec3Toggle); sec3Body = v.findViewById(R.id.sec3Body);
        sec4Toggle = v.findViewById(R.id.sec4Toggle); sec4Body = v.findViewById(R.id.sec4Body);
        sec5Toggle = v.findViewById(R.id.sec5Toggle); sec5Body = v.findViewById(R.id.sec5Body);
        sec6Toggle = v.findViewById(R.id.sec6Toggle); sec6Body = v.findViewById(R.id.sec6Body);
        sec7Toggle = v.findViewById(R.id.sec7Toggle); sec7Body = v.findViewById(R.id.sec7Body);

        rgOwnerType = v.findViewById(R.id.rgOwnerType);

        etAddress = v.findViewById(R.id.etAddress);
        etAddressDetail = v.findViewById(R.id.etAddressDetail);
        btnSearchAddress = v.findViewById(R.id.btnSearchAddress);
        rgCampus = v.findViewById(R.id.rgCampus);
        rgCampusDistance = v.findViewById(R.id.rgCampusDistance);

        rgSizeUnit = v.findViewById(R.id.rgSizeUnit);
        etRoomSize = v.findViewById(R.id.etRoomSize);
        rgRoomType = v.findViewById(R.id.rgRoomType);
        rgRoomStructure = v.findViewById(R.id.rgRoomStructure);

        rgContractType = v.findViewById(R.id.rgContractType);
        etDeposit = v.findViewById(R.id.etDeposit);
        etMonthly = v.findViewById(R.id.etMonthly);
        etMgmtFee = v.findViewById(R.id.etMgmtFee);
        cbDepositAdjustable = v.findViewById(R.id.cbDepositAdjustable);

        rgMoveIn = v.findViewById(R.id.rgMoveIn);
        rbPick = v.findViewById(R.id.rbPick);
        datePickerMoveIn = v.findViewById(R.id.datePickerMoveIn);

        cbPet = v.findViewById(R.id.cbPet);
        cbHasuk = v.findViewById(R.id.cbHasuk);
        cbDuplex = v.findViewById(R.id.cbDuplex);
        cbRooftop = v.findViewById(R.id.cbRooftop);
        cbAbove3F = v.findViewById(R.id.cbAbove3F);
        cbElevator = v.findViewById(R.id.cbElevator);

        etOneLine = v.findViewById(R.id.etOneLine);
        btnNextFromForm = v.findViewById(R.id.btnNextFromForm);

        btnAddPhoto = v.findViewById(R.id.btnAddPhoto);

        rvPhotoThumbs = v.findViewById(R.id.rvPhotoThumbs);

        etIntro = v.findViewById(R.id.etIntro);
        btnSubmit = v.findViewById(R.id.btnSubmit);

        btnConfirmDone = v.findViewById(R.id.btnConfirmDone);
    }

    private void go(Screen to) {
        current = to;

        if (topBar != null) {
            topBar.setVisibility((to == Screen.FORM || to == Screen.PHOTO) ? View.VISIBLE : View.GONE);
        }

        formRoot.setVisibility(to == Screen.FORM ? View.VISIBLE : View.GONE);
        photoRoot.setVisibility(to == Screen.PHOTO ? View.VISIBLE : View.GONE);
        doneRoot.setVisibility(to == Screen.DONE ? View.VISIBLE : View.GONE);
    }

    private void setupAccordion() {
        setupOne(sec1Toggle, sec1Body);
        setupOne(sec2Toggle, sec2Body);
        setupOne(sec3Toggle, sec3Body);
        setupOne(sec4Toggle, sec4Body);
        setupOne(sec5Toggle, sec5Body);
        setupOne(sec6Toggle, sec6Body);
        setupOne(sec7Toggle, sec7Body);
    }

    private void setupOne(ImageButton toggle, LinearLayout body) {
        if (toggle == null || body == null) return;
        body.setVisibility(View.GONE);
        toggle.setOnClickListener(v ->
                body.setVisibility(body.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE)
        );
    }


    // 썸네일 RecyclerView 세팅 + 드래그&드롭 + 탭 삭제
    private void setupThumbRecycler() {
        if (rvPhotoThumbs == null) return;

        rvPhotoThumbs.setLayoutManager(new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false
        ));

        photoThumbAdapter = new PhotoThumbAdapter(draft.photos, (pos, uri) -> {
            // 탭하면 삭제 확인
            new android.app.AlertDialog.Builder(requireContext())
                    .setTitle("사진 삭제")
                    .setMessage("이 사진을 삭제할까요?")
                    .setPositiveButton("삭제", (d, w) -> removePhotoAt(pos))
                    .setNegativeButton("취소", null)
                    .show();
        });

        rvPhotoThumbs.setAdapter(photoThumbAdapter);

        // 길게 눌러 드래그로 순서 변경
        ItemTouchHelper helper = new ItemTouchHelper(
                new ItemTouchHelper.SimpleCallback(
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT, 0
                ) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {
                        int from = viewHolder.getAdapterPosition();
                        int to = target.getAdapterPosition();
                        if (from < 0 || to < 0) return false;

                        Collections.swap(draft.photos, from, to);
                        photoThumbAdapter.notifyItemMoved(from, to);
                        photoThumbAdapter.notifyItemRangeChanged(0, draft.photos.size()); // 대표 표시 갱신
                        return true;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) { }

                    @Override
                    public boolean isLongPressDragEnabled() {
                        return true;
                    }
                }
        );
        helper.attachToRecyclerView(rvPhotoThumbs);
    }

    // 위치로 삭제(원격 URL이면 삭제 예약)
    private void removePhotoAt(int position) {
        if (position < 0 || position >= draft.photos.size()) return;

        String target = draft.photos.get(position);
        draft.photos.remove(position);

        // 원격(https) 사진은 Storage 삭제 예약 (수정 모드에서 저장 완료 후 삭제)
        if (!TextUtils.isEmpty(target) &&
                (target.startsWith("http://") || target.startsWith("https://"))) {
            pendingDeleteRemoteUrls.add(target);
        }

        if (photoThumbAdapter != null) {
            photoThumbAdapter.notifyItemRemoved(position);
            photoThumbAdapter.notifyItemRangeChanged(0, draft.photos.size());
        }
    }

    // 수정 저장 완료 후 예약된 원격 사진 삭제
    private void deleteRemotePhotosIfNeeded() {
        if (pendingDeleteRemoteUrls.isEmpty()) return;

        FirebaseStorage storage = FirebaseStorage.getInstance();
        for (String url : pendingDeleteRemoteUrls) {
            try {
                StorageReference ref = storage.getReferenceFromUrl(url);
                ref.delete();
            } catch (Exception ignored) {}
        }
        pendingDeleteRemoteUrls.clear();
    }

    private void setupResultLaunchers() {

        addressLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != Activity.RESULT_OK) return;
                    Intent data = result.getData();
                    if (data == null) return;

                    String addr = data.getStringExtra(AddressSearchActivity.EXTRA_ROAD_ADDR);
                    String zip  = data.getStringExtra(AddressSearchActivity.EXTRA_ZIP_NO);

                    if (addr != null) etAddress.setText(addr);
                    draft.zipNo = zip;
                }
        );

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != Activity.RESULT_OK) return;
                    Intent data = result.getData();
                    if (data == null) return;

                    Uri uri = data.getData();
                    if (uri == null) return;

                    draft.photos.add(uri.toString());
                    if (photoThumbAdapter != null) {
                        photoThumbAdapter.notifyItemInserted(draft.photos.size() - 1);
                        photoThumbAdapter.notifyItemRangeChanged(0, draft.photos.size());
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && cameraImageUri != null) {

                        draft.photos.add(cameraImageUri.toString());
                        if (photoThumbAdapter != null) {
                            photoThumbAdapter.notifyItemInserted(draft.photos.size() - 1);
                            photoThumbAdapter.notifyItemRangeChanged(0, draft.photos.size());
                        }
                    }
                    cameraImageUri = null;
                }
        );
    }

    private void setupFormEvents() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (current == Screen.PHOTO) {
                    go(Screen.FORM);
                    return;
                }
                if (isEditMode) {
                    if (getActivity() != null) getActivity().finish();
                    return;
                }
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).selectHomeTab();
                }
            });
        }

        btnSearchAddress.setOnClickListener(v -> {
            Intent i = new Intent(requireContext(), AddressSearchActivity.class);
            addressLauncher.launch(i);
            requireActivity().overridePendingTransition(
                    android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right
            );
        });

        rgOwnerType.setOnCheckedChangeListener((g, id) -> draft.ownerType = textFromRadio(g, id));
        rgCampus.setOnCheckedChangeListener((g, id) -> draft.campus = textFromRadio(g, id));
        rgCampusDistance.setOnCheckedChangeListener((g, id) -> draft.campusDistance = textFromRadio(g, id));
        rgRoomType.setOnCheckedChangeListener((g, id) -> draft.roomType = textFromRadio(g, id));
        rgRoomStructure.setOnCheckedChangeListener((g, id) -> draft.roomStructure = textFromRadio(g, id));
        rgContractType.setOnCheckedChangeListener((g, id) -> draft.contractType = textFromRadio(g, id));

        rgSizeUnit.setOnCheckedChangeListener((g, id) -> {
            if (id == R.id.rbSqm) draft.roomSizeUnit = "m2";
            else if (id == R.id.rbPyeong) draft.roomSizeUnit = "평";
        });

        rgMoveIn.setOnCheckedChangeListener((g, id) -> {
            draft.moveInType = textFromRadio(g, id);
            boolean pick = "날짜 선택".equals(draft.moveInType);
            datePickerMoveIn.setVisibility(pick ? View.VISIBLE : View.GONE);
            if (!pick) draft.moveInDate = null;
            updatePickLabel();
        });

        Calendar c = Calendar.getInstance();
        datePickerMoveIn.init(
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH),
                (view, y, m, d) -> {
                    draft.moveInDate = y + "-" + two(m + 1) + "-" + two(d);
                    updatePickLabel();
                }
        );

        btnNextFromForm.setOnClickListener(v -> {
            if (!validateForm()) return;

            draft.address = etAddress.getText().toString().trim();
            draft.addressDetail = etAddressDetail.getText().toString().trim();
            draft.roomSize = etRoomSize.getText().toString().trim();
            draft.deposit = etDeposit.getText().toString().trim();
            draft.monthly = etMonthly.getText().toString().trim();
            draft.mgmtFee = etMgmtFee.getText().toString().trim();
            draft.oneLine = etOneLine.getText().toString().trim();
            draft.depositAdjustable = cbDepositAdjustable.isChecked();

            draft.extraOptions.clear();
            if (cbPet.isChecked()) draft.extraOptions.add("반려동물 가능");
            if (cbHasuk.isChecked()) draft.extraOptions.add("하숙");
            if (cbDuplex.isChecked()) draft.extraOptions.add("복층");
            if (cbRooftop.isChecked()) draft.extraOptions.add("옥탑");
            if (cbAbove3F.isChecked()) draft.extraOptions.add("3층 이상 건물");
            if (cbElevator.isChecked()) draft.extraOptions.add("엘리베이터");

            go(Screen.PHOTO);
        });
    }

    private void setupPhotoEvents() {
        btnAddPhoto.setOnClickListener(v -> {
            String[] items = {"갤러리에서 선택", "카메라로 촬영"};
            new android.app.AlertDialog.Builder(requireContext())
                    .setTitle("사진 추가")
                    .setItems(items, (dialog, which) -> {
                        if (which == 0) openGallery();
                        else openCamera();
                    }).show();
        });

        btnSubmit.setOnClickListener(v -> {
            draft.intro = etIntro.getText().toString().trim();
            if (TextUtils.isEmpty(draft.intro)) {
                toast("우리집 소개를 입력해 주세요");
                return;
            }
            go(Screen.DONE);
        });
    }

    private void setupDoneEvents() {
        btnConfirmDone.setOnClickListener(v -> {

            btnConfirmDone.setEnabled(false);

            try {
                Listing listing = Listing.fromDraft(draft);

                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                if (user == null) {
                    btnConfirmDone.setEnabled(true);
                    toast("로그인이 필요합니다. 다시 로그인 해주세요.");
                    return;
                }

                if (TextUtils.isEmpty(listing.ownerUid)) {
                    listing.ownerUid = user.getUid();
                }

                FirebaseFirestore db = FirebaseFirestore.getInstance();

                if (isEditMode && !TextUtils.isEmpty(editListingId)) {
                    uploadAllPhotosAndSave(editListingId, listing, true);
                    return;
                }

                String listingId = db.collection("listings").document().getId();
                uploadAllPhotosAndSave(listingId, listing, false);

            } catch (Exception e) {
                btnConfirmDone.setEnabled(true);
                toast("게시 처리 중 오류: " + e.getClass().getSimpleName());
                e.printStackTrace();
            }
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(requireActivity().getPackageManager()) == null) {
            toast("이 기기에는 카메라 앱이 없어요.");
            return;
        }

        try {
            File photoFile = createImageFile();
            cameraImageUri = FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    photoFile
            );

            intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, cameraImageUri);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            cameraLauncher.launch(intent);

        } catch (Exception e) {
            e.printStackTrace();
            toast("카메라 파일 생성 실패");
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.KOREA).format(new Date());
        File storageDir = requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile("IMG_" + timeStamp + "_", ".jpg", storageDir);
    }

    private void updatePickLabel() {
        String base = "날짜 선택";
        rbPick.setText(TextUtils.isEmpty(draft.moveInDate) ? base : base + " (" + draft.moveInDate + ")");
    }

    private String textFromRadio(RadioGroup group, @IdRes int checkedId) {
        if (checkedId == -1) return null;
        RadioButton rb = group.findViewById(checkedId);
        return rb != null ? rb.getText().toString() : null;
    }

    private String two(int n) { return (n < 10 ? "0" : "") + n; }

    private boolean validateForm() {
        if (draft.ownerType == null) { toast("1. 집주인/세입자를 선택해 주세요"); return false; }
        if (TextUtils.isEmpty(etAddress.getText())) { toast("2. 우리집 주소를 입력해 주세요"); return false; }
        if (TextUtils.isEmpty(etRoomSize.getText())) { toast("3. 방/매물 면적을 입력해 주세요"); return false; }
        if (draft.roomSizeUnit == null) { toast("면적 단위를 선택해 주세요"); return false; }
        if (draft.contractType == null) { toast("4. 계약방식을 선택해 주세요"); return false; }
        if (rgMoveIn.getCheckedRadioButtonId() == -1) { toast("5. 입주 가능일을 선택해 주세요"); return false; }
        if ("날짜 선택".equals(draft.moveInType) && TextUtils.isEmpty(draft.moveInDate)) {
            toast("입주 날짜를 선택해 주세요"); return false;
        }
        if (TextUtils.isEmpty(etOneLine.getText())) { toast("7. 한 줄 소개를 입력해 주세요"); return false; }
        return true;
    }

    // 사진을 Storage에 업로드 → downloadUrl 리스트를 listing.photos에 채우고 Firestore에 저장
    private void uploadAllPhotosAndSave(String listingId, Listing listing, boolean isUpdate) {
        List<String> mixed = draft.photos;
        if (mixed == null) mixed = new ArrayList<>();

        // 원본 순서만큼 자리 확보 (index 유지)
        ArrayList<String> finalUrls = new ArrayList<>(Collections.nCopies(mixed.size(), null));

        // 업로드해야 하는 항목: (index, uri)
        class UploadItem {
            int index;
            Uri uri;
            UploadItem(int index, Uri uri) { this.index = index; this.uri = uri; }
        }
        ArrayList<UploadItem> toUpload = new ArrayList<>();

        for (int i = 0; i < mixed.size(); i++) {
            String s = mixed.get(i);
            if (TextUtils.isEmpty(s)) continue;

            if (s.startsWith("http://") || s.startsWith("https://")) {
                finalUrls.set(i, s); // 기존 URL도 index에 그대로
            } else {
                toUpload.add(new UploadItem(i, Uri.parse(s)));
            }
        }

        // 업로드할 로컬이 없으면 그대로 저장
        if (toUpload.isEmpty()) {
            listing.photos = compactNonNull(finalUrls);
            saveOrUpdate(listingId, listing, isUpdate);
            return;
        }

        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference baseRef = storage.getReference().child("listings").child(listingId);

        final int totalUpload = toUpload.size();
        final int[] successCount = {0};

        for (int k = 0; k < totalUpload; k++) {
            UploadItem item = toUpload.get(k);

            String fileName = "photo_" + System.currentTimeMillis() + "_" + item.index + ".jpg";
            StorageReference fileRef = baseRef.child(fileName);

            fileRef.putFile(item.uri)
                    .addOnSuccessListener(taskSnapshot ->
                            fileRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                                finalUrls.set(item.index, downloadUri.toString());
                                successCount[0]++;

                                if (successCount[0] == totalUpload) {
                                    listing.photos = compactNonNull(finalUrls);
                                    saveOrUpdate(listingId, listing, isUpdate);
                                }
                            })
                    )
                    .addOnFailureListener(e -> {
                        btnConfirmDone.setEnabled(true);
                        toast("사진 업로드 실패: " + e.getMessage());
                    });
        }
    }
    // null 제거해서 최종 리스트 만들기
    private ArrayList<String> compactNonNull(List<String> list) {
        ArrayList<String> out = new ArrayList<>();
        for (String s : list) if (!TextUtils.isEmpty(s)) out.add(s);
        return out;
    }

    // 저장 로직 한 곳으로
    private void saveOrUpdate(String listingId, Listing listing, boolean isUpdate) {
        if (isUpdate) {
            FirebaseFirestore.getInstance().collection("listings")
                    .document(listingId)
                    .set(listing, SetOptions.merge())
                    .addOnSuccessListener(unused -> {
                        deleteRemotePhotosIfNeeded();
                        toast("수정 완료!");
                        btnConfirmDone.setEnabled(true);
                        if (getActivity() != null) getActivity().finish();
                    })
                    .addOnFailureListener(e -> {
                        btnConfirmDone.setEnabled(true);
                        toast("수정 실패: " + e.getMessage());
                    });
        } else {
            saveListingToFirestore(listingId, listing);
        }
    }

    private void loadListingForEdit(String listingId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("listings").document(listingId).get()
                .addOnSuccessListener(doc -> {
                    Listing l = doc.toObject(Listing.class);
                    if (l == null) return;

                    draft.ownerType = l.ownerType;
                    draft.address = l.address;
                    draft.addressDetail = l.addressDetail;
                    draft.zipNo = l.zipNo;
                    draft.roomSizeUnit = l.roomSizeUnit;
                    draft.roomSize = l.roomSize;
                    draft.contractType = l.contractType;
                    draft.deposit = l.deposit;
                    draft.monthly = l.monthly;
                    draft.mgmtFee = l.mgmtFee;
                    draft.moveInType = l.moveInType;
                    draft.moveInDate = l.moveInDate;
                    draft.oneLine = l.oneLine;
                    draft.depositAdjustable = l.depositAdjustable;
                    draft.campus = l.campus;
                    draft.campusDistance = l.campusDistance;
                    draft.roomType = l.roomType;
                    draft.roomStructure = l.roomStructure;
                    draft.extraOptions = (l.extraOptions != null) ? l.extraOptions : new ArrayList<>();

                    // 기존 사진 URL 유지 + RecyclerView 갱신
                    draft.photos.clear();
                    if (l.photos != null) draft.photos.addAll(l.photos);
                    if (photoThumbAdapter != null) photoThumbAdapter.notifyDataSetChanged();

                    draft.intro = l.intro;

                    etAddress.setText(draft.address != null ? draft.address : "");
                    etAddressDetail.setText(draft.addressDetail != null ? draft.addressDetail : "");
                    etRoomSize.setText(draft.roomSize != null ? draft.roomSize : "");
                    etDeposit.setText(draft.deposit != null ? draft.deposit : "");
                    etMonthly.setText(draft.monthly != null ? draft.monthly : "");
                    etMgmtFee.setText(draft.mgmtFee != null ? draft.mgmtFee : "");
                    etOneLine.setText(draft.oneLine != null ? draft.oneLine : "");
                    etIntro.setText(draft.intro != null ? draft.intro : "");

                    checkRadioByText(rgOwnerType, draft.ownerType);
                    checkRadioByText(rgCampus, draft.campus);
                    checkRadioByText(rgCampusDistance, draft.campusDistance);
                    checkRadioByText(rgRoomType, draft.roomType);
                    checkRadioByText(rgRoomStructure, draft.roomStructure);
                    checkRadioByText(rgContractType, draft.contractType);
                    checkRadioByText(rgMoveIn, draft.moveInType);

                    if ("m2".equals(draft.roomSizeUnit)) {
                        rgSizeUnit.check(R.id.rbSqm);
                    } else if ("평".equals(draft.roomSizeUnit)) {
                        rgSizeUnit.check(R.id.rbPyeong);
                    }

                    if (draft.extraOptions != null) {
                        cbPet.setChecked(draft.extraOptions.contains("반려동물 가능"));
                        cbHasuk.setChecked(draft.extraOptions.contains("하숙"));
                        cbDuplex.setChecked(draft.extraOptions.contains("복층"));
                        cbRooftop.setChecked(draft.extraOptions.contains("옥탑"));
                        cbAbove3F.setChecked(draft.extraOptions.contains("3층 이상 건물"));
                        cbElevator.setChecked(draft.extraOptions.contains("엘리베이터"));
                    }
                    cbDepositAdjustable.setChecked(draft.depositAdjustable);

                    if (!TextUtils.isEmpty(draft.moveInDate)) {
                        String[] parts = draft.moveInDate.split("-");
                        if (parts.length == 3) {
                            int y = Integer.parseInt(parts[0]);
                            int m = Integer.parseInt(parts[1]) - 1;
                            int d = Integer.parseInt(parts[2]);
                            datePickerMoveIn.updateDate(y, m, d);
                            updatePickLabel();
                        }
                    }
                })
                .addOnFailureListener(e -> toast("수정 데이터 불러오기 실패: " + e.getMessage()));
    }

    private void saveListingToFirestore(String listingId, Listing listing) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("listings")
                .document(listingId)
                .set(listing)
                .addOnSuccessListener(unused -> {
                    toast("방 게시 완료!");
                    resetDraftAndUi();

                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).selectHomeTab();
                    }

                    btnConfirmDone.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    btnConfirmDone.setEnabled(true);
                    toast("게시 저장 실패: " + e.getMessage());
                });
    }

    private void checkRadioByText(RadioGroup group, String value) {
        if (group == null || value == null) return;

        for (int i = 0; i < group.getChildCount(); i++) {
            View v = group.getChildAt(i);
            if (v instanceof RadioButton) {
                RadioButton rb = (RadioButton) v;
                if (value.equals(rb.getText().toString())) {
                    rb.setChecked(true);
                    break;
                }
            }
        }
    }

    private void resetDraftAndUi() {
        draft.ownerType = null;
        draft.address = null;
        draft.addressDetail = null;
        draft.zipNo = null;
        draft.roomSizeUnit = null;
        draft.roomSize = null;
        draft.contractType = null;
        draft.deposit = null;
        draft.monthly = null;
        draft.mgmtFee = null;
        draft.moveInType = null;
        draft.moveInDate = null;
        draft.oneLine = null;
        draft.intro = null;
        draft.depositAdjustable = false;
        draft.campus = null;
        draft.campusDistance = null;
        draft.roomType = null;
        draft.roomStructure = null;
        draft.extraOptions.clear();
        draft.photos.clear();

        etAddress.setText("");
        etAddressDetail.setText("");
        etRoomSize.setText("");
        etDeposit.setText("");
        etMonthly.setText("");
        etMgmtFee.setText("");
        etOneLine.setText("");
        etIntro.setText("");

        rgOwnerType.clearCheck();
        rgCampus.clearCheck();
        rgCampusDistance.clearCheck();
        rgSizeUnit.clearCheck();
        rgRoomType.clearCheck();
        rgRoomStructure.clearCheck();
        rgContractType.clearCheck();
        rgMoveIn.clearCheck();

        cbDepositAdjustable.setChecked(false);
        cbPet.setChecked(false);
        cbHasuk.setChecked(false);
        cbDuplex.setChecked(false);
        cbRooftop.setChecked(false);
        cbAbove3F.setChecked(false);
        cbElevator.setChecked(false);

        // LinearLayout 비우기 제거 → RecyclerView 갱신
        if (photoThumbAdapter != null) photoThumbAdapter.notifyDataSetChanged();

        cameraImageUri = null;
        pendingDeleteRemoteUrls.clear();

        go(Screen.FORM);
    }

    private void toast(String s) {
        Toast.makeText(requireContext(), s, Toast.LENGTH_SHORT).show();
    }
}
