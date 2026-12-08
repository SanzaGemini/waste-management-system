package com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.Unit;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.exceptions.NotFoundException;
import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.models.Category;
import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.models.CategoryDTO;
import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.repository.CategoryRepository;
import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.service.CategoryService;

public class CategoryUnitTests {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private CategoryDTO categoryDTO;
    private Category category;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        categoryDTO = new CategoryDTO();
        categoryDTO.setTitle("Recyclables");
        category = new Category(categoryDTO);
        category.setId(1L);
    }

    @Test
    public void testSaveCategory() {
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        Category savedCategory = categoryService.saveCategory(categoryDTO);

        verify(categoryRepository, times(1)).save(any(Category.class));
        assertEquals("Recyclables", savedCategory.getTitle());
    }

    @Test
    public void testGetCategoryById() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        Optional<Category> retrievedCategory = categoryService.getCategoryById(1L);

        assertTrue(retrievedCategory.isPresent());
        assertEquals("Recyclables", retrievedCategory.get().getTitle());
    }

    @Test
    public void testGetCategoryByIdNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> categoryService.getCategoryById(99L));

        assertEquals("Category with ID 99 could not be found", ex.getMessage());
    }

    @Test
    public void testGetCategories() {
        CategoryDTO otherDTO = new CategoryDTO();
        otherDTO.setTitle("Hazardous Waste");
        when(categoryRepository.findAll()).thenReturn(List.of(category, new Category(otherDTO)));

        List<Category> categories = categoryService.getCategories();

        assertEquals(2, categories.size());
        assertEquals("Recyclables", categories.get(0).getTitle());
        assertEquals("Hazardous Waste", categories.get(1).getTitle());
    }

    @Test
    public void testUpdateCategory() {
        CategoryDTO updateDTO = new CategoryDTO();
        updateDTO.setTitle("Household Recyclables");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Category updatedCategory = categoryService.updateCategory(1L, updateDTO);

        verify(categoryRepository, times(1)).save(category);
        assertEquals("Household Recyclables", updatedCategory.getTitle());
    }

    @Test
    public void testUpdateCategoryWithNullTitleKeepsExistingTitle() {
        CategoryDTO updateDTO = new CategoryDTO();  // title left null
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Category updatedCategory = categoryService.updateCategory(1L, updateDTO);

        assertEquals("Recyclables", updatedCategory.getTitle());
    }

    @Test
    public void testUpdateCategoryNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> categoryService.updateCategory(99L, categoryDTO));

        assertEquals("Category not found for update", ex.getMessage());
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    public void testDeleteCategory() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        categoryService.deleteCategory(1L);

        verify(categoryRepository, times(1)).delete(category);
    }

    @Test
    public void testDeleteCategoryNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> categoryService.deleteCategory(99L));

        assertEquals("Category not found for deletion", ex.getMessage());
        verify(categoryRepository, never()).delete(any(Category.class));
    }
}
