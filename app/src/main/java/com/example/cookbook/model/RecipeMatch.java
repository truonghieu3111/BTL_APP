package com.example.cookbook.model;

import java.util.List;

/**
 * [A] Kết quả "Tìm theo nguyên liệu": một công thức kèm số nguyên liệu người dùng đang có
 * và tên các nguyên liệu còn thiếu. Chỉ dùng để hiển thị, không lưu vào CSDL.
 */
public class RecipeMatch {

    private final Recipe recipe;
    private final int matchedCount;
    private final int totalCount;
    private final List<String> missingNames;

    public RecipeMatch(Recipe recipe, int matchedCount, int totalCount, List<String> missingNames) {
        this.recipe = recipe;
        this.matchedCount = matchedCount;
        this.totalCount = totalCount;
        this.missingNames = missingNames;
    }

    public Recipe getRecipe() { return recipe; }

    /** Số nguyên liệu của món mà người dùng đã chọn. */
    public int getMatchedCount() { return matchedCount; }

    /** Tổng số nguyên liệu của món. */
    public int getTotalCount() { return totalCount; }

    /** Tên các nguyên liệu của món mà người dùng chưa chọn. */
    public List<String> getMissingNames() { return missingNames; }
}