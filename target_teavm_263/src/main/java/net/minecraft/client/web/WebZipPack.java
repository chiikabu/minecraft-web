// minecraft-web by chiikabu (https://github.com/chiikabu)

package net.minecraft.client.web;

import java.io.ByteArrayInputStream;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public final class WebZipPack {
	private static final int MAX_ENTRIES = 16384;
	private static final long MAX_TOTAL_BYTES = 128L * 1024L * 1024L;
	private static final int MAX_ENTRY_BYTES = 32 * 1024 * 1024;

	private WebZipPack() {
	}

	@Nullable
	public static Set<String> entryNames(final byte[] archive) {
		Set<String> names = new LinkedHashSet<>();
		int count = 0;
		try (java.util.zip.ZipInputStream in = new java.util.zip.ZipInputStream(new ByteArrayInputStream(archive))) {
			java.util.zip.ZipEntry entry;
			while ((entry = in.getNextEntry()) != null) {
				if (entry.isDirectory()) {
					continue;
				}
				if (++count > MAX_ENTRIES) {
					return null;
				}
				names.add(entry.getName());
			}
		} catch (Throwable e) {
			System.out.println("[26.3-web] not a readable zip: " + e);
			return null;
		}
		return names.isEmpty() ? null : names;
	}

	@Nullable
	public static Map<String, byte[]> unzip(final byte[] archive) {
		Map<String, byte[]> entries = new LinkedHashMap<>();
		int count = 0;
		long totalBytes = 0L;
		try (java.util.zip.ZipInputStream in = new java.util.zip.ZipInputStream(new ByteArrayInputStream(archive))) {
			java.util.zip.ZipEntry entry;
			byte[] buffer = new byte[8192];
			while ((entry = in.getNextEntry()) != null) {
				if (entry.isDirectory()) {
					continue;
				}
				if (++count > MAX_ENTRIES) {
					return null;
				}
				long declared = entry.getSize();
				int initCap = declared > 0L ? (int) Math.min(declared, 4L * 1024L * 1024L) : 1024;
				java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(initCap);
				int entryBytes = 0;
				int n;
				while ((n = in.read(buffer, 0, buffer.length)) > 0) {
					entryBytes += n;
					totalBytes += n;
					if (entryBytes > MAX_ENTRY_BYTES || totalBytes > MAX_TOTAL_BYTES) {
						return null;
					}
					out.write(buffer, 0, n);
				}
				entries.put(entry.getName(), out.toByteArray());
			}
		} catch (Throwable e) {
			System.out.println("[26.3-web] not a readable zip: " + e);
			return null;
		}
		return entries.isEmpty() ? null : entries;
	}
}
