package com.example.urlshortener.util;

public class Base62Encoder {
	private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

	public static String encode(long value) {
		if (value == 0) {
			return "0";
		}
		StringBuilder result = new StringBuilder();
		while (value > 0) {
			int remainder = (int) (value % 62);
			result.append(BASE62.charAt(remainder));
			value /= 62;
		}
		return result.reverse().toString();
	}
}
