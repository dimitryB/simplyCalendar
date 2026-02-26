/*
 * Copyright 2026 dbur
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.kitten.offlinecalendar.data.repository;

import com.kitten.offlinecalendar.data.db.CategoryDao;
import com.kitten.offlinecalendar.domain.model.Category;

import java.util.List;

public class CategoryRepositoryImpl implements CategoryRepository {
    private final CategoryDao categoryDao;

    public CategoryRepositoryImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryDao.getAll();
    }

    @Override
    public Category getDefaultCategory() {
        return categoryDao.getDefaultCategory();
    }

    @Override
    public Category getCategory(long categoryId) {
        return categoryDao.getById(categoryId);
    }

    @Override
    public long addCategory(String name, String colorHex) {
        return categoryDao.insert(name, colorHex, false);
    }

    @Override
    public void renameCategory(long categoryId, String newName) {
        categoryDao.rename(categoryId, newName);
    }

    @Override
    public void updateCategoryColor(long categoryId, String colorHex) {
        categoryDao.updateColor(categoryId, colorHex);
    }

    @Override
    public void deleteCategory(long categoryId) {
        Category category = categoryDao.getById(categoryId);
        if (category == null || category.isDefault) {
            return;
        }

        Category fallback = categoryDao.getDefaultCategory();
        if (fallback == null) {
            return;
        }

        categoryDao.reassignEvents(categoryId, fallback.id);
        categoryDao.delete(categoryId);
    }
}
