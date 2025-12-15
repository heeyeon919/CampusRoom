package com.example.loginactivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class AddressSearchActivity extends AppCompatActivity {

    // WriteFragment에서 상수로 getStringExtra 하기 위한 key 통일
    public static final String EXTRA_ROAD_ADDR = "roadAddr";
    public static final String EXTRA_ZIP_NO   = "zipNo";
    private EditText etKeyword;
    private Button btnSearch;
    private TextView tvMessage;
    private ListView listView;

    // 리스트에 실제 데이터 보관
    private final List<JusoItem> jusoList = new ArrayList<>();
    private final List<String> displayList = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private static final String CONFIRM_KEY =
            "devU01TX0FVVEgyMDI1MTIwNjE5NDEyMjExNjUzOTg=";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address_search);

        etKeyword = findViewById(R.id.etKeyword);
        btnSearch = findViewById(R.id.btnSearch);
        tvMessage = findViewById(R.id.tvMessage);
        listView = findViewById(R.id.listView);

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );
        listView.setAdapter(adapter);

        // 검색 버튼
        btnSearch.setOnClickListener(v -> {
            String keyword = etKeyword.getText().toString().trim();
            if (TextUtils.isEmpty(keyword)) {
                Toast.makeText(this, "검색어를 입력해 주세요", Toast.LENGTH_SHORT).show();
                return;
            }
            searchAddress(keyword);
        });

        // 항목 선택 → 호출한 Fragment(WriteFragment)로 값 리턴
        listView.setOnItemClickListener((AdapterView<?> parent, android.view.View view, int position, long id) -> {
            if (position < 0 || position >= jusoList.size()) return;
            JusoItem item = jusoList.get(position);

            Intent result = new Intent();
            result.putExtra(EXTRA_ROAD_ADDR, item.roadAddr);
            result.putExtra(EXTRA_ZIP_NO, item.zipNo);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    /** Juso 도로명 주소 검색 API 호출 */
    private void searchAddress(String keyword) {
        tvMessage.setText("검색 중입니다...");

        new Thread(() -> {
            try {
                String apiUrl = "https://business.juso.go.kr/addrlink/addrLinkApi.do";
                StringBuilder sb = new StringBuilder(apiUrl);
                sb.append("?currentPage=1");
                sb.append("&countPerPage=20");
                sb.append("&keyword=").append(URLEncoder.encode(keyword, "UTF-8"));
                sb.append("&confmKey=").append(CONFIRM_KEY);
                sb.append("&resultType=json");

                URL url = new URL(sb.toString());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int code = conn.getResponseCode();
                BufferedReader br;
                if (code == HttpURLConnection.HTTP_OK) {
                    br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                } else {
                    br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "UTF-8"));
                }

                String line;
                StringBuilder response = new StringBuilder();
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();
                conn.disconnect();

                parseResult(response.toString());
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> tvMessage.setText("검색 중 오류가 발생했습니다."));
            }
        }).start();
    }

    /** Juso JSON 응답 파싱 */
    private void parseResult(String json) {
        try {
            JSONObject root = new JSONObject(json);
            JSONObject results = root.getJSONObject("results");
            JSONObject common = results.getJSONObject("common");
            String errorCode = common.getString("errorCode");
            String errorMessage = common.getString("errorMessage");

            if (!"0".equals(errorCode)) {
                runOnUiThread(() -> {
                    jusoList.clear();
                    displayList.clear();
                    adapter.notifyDataSetChanged();
                    tvMessage.setText("오류: " + errorMessage);
                });
                return;
            }

            JSONArray jArr = results.getJSONArray("juso");
            jusoList.clear();
            displayList.clear();

            for (int i = 0; i < jArr.length(); i++) {
                JSONObject o = jArr.getJSONObject(i);
                String roadAddr = o.getString("roadAddr");
                String jibunAddr = o.optString("jibunAddr");
                String zipNo = o.getString("zipNo");

                JusoItem item = new JusoItem();
                item.roadAddr = roadAddr;
                item.jibunAddr = jibunAddr;
                item.zipNo = zipNo;
                jusoList.add(item);

                displayList.add(roadAddr + " (" + zipNo + ")");
            }

            runOnUiThread(() -> {
                adapter.notifyDataSetChanged();
                tvMessage.setText(jusoList.isEmpty() ? "검색 결과가 없습니다." : "목록에서 주소를 선택해 주세요.");
            });

        } catch (Exception e) {
            e.printStackTrace();
            runOnUiThread(() -> tvMessage.setText("응답 파싱 중 오류가 발생했습니다."));
        }
    }

    static class JusoItem {
        String roadAddr;
        String jibunAddr;
        String zipNo;
    }
}
