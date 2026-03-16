package com.jesper.seckill.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jesper.seckill.bean.User;

public class UserUtil {

	private static final String LOGIN_URL = "http://localhost:8080/login/do_login";
	private static final String TOKEN_FILE = "tokens.txt";
	private static final String DEFAULT_PASSWORD = "123456";
	private static final String DEFAULT_SALT = "1a2b3c";
	private static final int BATCH_SIZE = 500;

	private static List<User> generateUsers(int count) {
		List<User> users = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			User user = new User();
			user.setId(13000000000L + i);
			user.setLoginCount(1);
			user.setNickname("user" + i);
			user.setRegisterDate(new Date());
			user.setSalt(DEFAULT_SALT);
			user.setPassword(MD5Util.inputPassToDbPass(DEFAULT_PASSWORD, user.getSalt()));
			users.add(user);
		}
		System.out.println("create user");
		return users;
	}

	private static void insertToDb(List<User> users) throws Exception {
		String sql = "insert into sk_user(login_count, nickname, register_date, salt, password, id) values(?,?,?,?,?,?)";
		try (Connection conn = DBUtil.getConn();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			for (int i = 0; i < users.size(); i++) {
				User user = users.get(i);
				pstmt.setInt(1, user.getLoginCount());
				pstmt.setString(2, user.getNickname());
				pstmt.setTimestamp(3, new Timestamp(user.getRegisterDate().getTime()));
				pstmt.setString(4, user.getSalt());
				pstmt.setString(5, user.getPassword());
				pstmt.setLong(6, user.getId());
				pstmt.addBatch();
				if ((i + 1) % BATCH_SIZE == 0) {
					pstmt.executeBatch();
				}
			}
			pstmt.executeBatch();
		}
		System.out.println("insert to db");
	}

	private static String doLogin(User user) throws Exception {
		URL url = new URL(LOGIN_URL);
		HttpURLConnection co = (HttpURLConnection) url.openConnection();
		try {
			co.setRequestMethod("POST");
			co.setDoOutput(true);
			String params = "mobile=" + user.getId() + "&password=" + MD5Util.inputPassToFormPass(DEFAULT_PASSWORD);
			try (OutputStream out = co.getOutputStream()) {
				out.write(params.getBytes(StandardCharsets.UTF_8));
				out.flush();
			}
			try (InputStream inputStream = co.getInputStream();
				 ByteArrayOutputStream bout = new ByteArrayOutputStream()) {
				byte[] buff = new byte[1024];
				int len;
				while ((len = inputStream.read(buff)) >= 0) {
					bout.write(buff, 0, len);
				}
				String response = bout.toString(StandardCharsets.UTF_8.name());
				JSONObject jo = JSON.parseObject(response);
				return jo.getString("data");
			}
		} finally {
			co.disconnect();
		}
	}

	private static void generateTokens(List<User> users) throws Exception {
		File file = new File(TOKEN_FILE);
		if (file.exists()) {
			file.delete();
		}
		try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
			for (User user : users) {
				String token = doLogin(user);
				System.out.println("create token : " + user.getId());
				String row = user.getId() + "," + token + "\r\n";
				raf.seek(raf.length());
				raf.write(row.getBytes(StandardCharsets.UTF_8));
				System.out.println("write to file : " + user.getId());
			}
		}
	}

	private static void createUser(int count) throws Exception {
		List<User> users = generateUsers(count);
		insertToDb(users);
		generateTokens(users);
		System.out.println("over");
	}

	public static void main(String[] args) throws Exception {
		createUser(5000);
	}
}
