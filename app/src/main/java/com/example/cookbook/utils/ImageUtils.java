package com.example.cookbook.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;

import com.example.cookbook.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * [A] Hàm hỗ trợ về ảnh món ăn:
 * - Chọn ảnh tạm theo danh mục (khi món chưa có ảnh).
 * - Copy ảnh người dùng chọn vào bộ nhớ trong của app và xóa ảnh khi không cần nữa.
 */
public final class ImageUtils {

    /** Thư mục con trong getFilesDir() chứa ảnh món ăn. */
    private static final String IMAGE_DIR = "recipe_images";
    /** Cạnh dài nhất của ảnh sau khi thu nhỏ (pixel). */
    private static final int MAX_IMAGE_SIZE = 1280;
    private static final int JPEG_QUALITY = 85;

    /** Ảnh tạm theo danh mục để giống thiết kế: id 1 xanh lá, id 2 cam đào, id 3 be vàng, rồi lặp lại. */
    private static final int[] PLACEHOLDERS = {
            R.drawable.recipe_placeholder_b,
            R.drawable.recipe_placeholder,
            R.drawable.recipe_placeholder_c
    };

    /** Màu nền tương ứng với từng ảnh tạm (trùng màu nền trong file vector). */
    private static final int[] PLACEHOLDER_BG = {
            0xFFEBE3D3,
            0xFFE6E9D8,
            0xFFF2DCCB
    };

    private ImageUtils() {
    }

    // ------------------------------------------------------------ Ảnh tạm

    public static int placeholderRes(long categoryId) {
        return PLACEHOLDERS[index(categoryId)];
    }

    public static int placeholderBgColor(long categoryId) {
        return PLACEHOLDER_BG[index(categoryId)];
    }

    private static int index(long categoryId) {
        return (int) (Math.abs(categoryId) % PLACEHOLDERS.length);
    }

    // ------------------------------------------------------------ Ảnh người dùng chọn

    /**
     * Copy ảnh từ thư viện vào bộ nhớ trong của app, thu nhỏ còn tối đa 1280 px và nén JPEG.
     * Chỉ lưu đường dẫn file vào CSDL, không lưu ảnh vào SQLite.
     * ImageDecoder tự xoay ảnh theo thông tin EXIF nên ảnh chụp dọc không bị nằm ngang.
     *
     * @return đường dẫn tuyệt đối của file mới, hoặc null nếu không đọc được ảnh
     */
    public static String copyToInternalStorage(Context context, Uri uri) {
        File dir = new File(context.getFilesDir(), IMAGE_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            return null;
        }
        File target = new File(dir, "recipe_" + System.currentTimeMillis() + ".jpg");
        try {
            ImageDecoder.Source source = ImageDecoder.createSource(context.getContentResolver(), uri);
            Bitmap bitmap = ImageDecoder.decodeBitmap(source, (decoder, info, src) -> {
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                int width = info.getSize().getWidth();
                int height = info.getSize().getHeight();
                int longest = Math.max(width, height);
                if (longest > MAX_IMAGE_SIZE) {
                    float scale = (float) MAX_IMAGE_SIZE / longest;
                    decoder.setTargetSize(Math.round(width * scale), Math.round(height * scale));
                }
            });
            try (FileOutputStream out = new FileOutputStream(target)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
            }
            bitmap.recycle();
            return target.getAbsolutePath();
        } catch (IOException | RuntimeException e) {
            if (target.exists()) {
                target.delete();
            }
            return null;
        }
    }

    /** Xóa file ảnh. Chỉ xóa file nằm trong thư mục ảnh của app, tránh xóa nhầm file khác. */
    public static void deleteFile(String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        File file = new File(path);
        File parent = file.getParentFile();
        if (file.exists() && parent != null && IMAGE_DIR.equals(parent.getName())) {
            file.delete();
        }
    }
}