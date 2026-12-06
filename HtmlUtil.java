package com.mishra;

public final class HtmlUtil {

	private HtmlUtil() {
	}

	/** Encodes a value for safe use in HTML element content and quoted attribute values. */
	public static String escape(Object value) {
		if (value == null)
			return "";
		String s = String.valueOf(value);
		StringBuilder sb = new StringBuilder(s.length());
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
				case '&': sb.append("&amp;"); break;
				case '<': sb.append("&lt;"); break;
				case '>': sb.append("&gt;"); break;
				case '"': sb.append("&quot;"); break;
				case '\'': sb.append("&#x27;"); break;
				case '/': sb.append("&#x2F;"); break;
				default: sb.append(c);
			}
		}
		return sb.toString();
	}
}
