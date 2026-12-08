package com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.Unit;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.exceptions.NotFoundException;
import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.models.Tip;
import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.models.TipDTO;
import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.repository.TipRepository;
import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.service.TipService;

public class TipsUnitTests {

    @Mock
    private TipRepository tipRepository;

    @InjectMocks
    private TipService tipService;

    private TipDTO tipDTO;
    private Tip tip;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        tipDTO = new TipDTO();
        tipDTO.setTitle("Rinse Containers");
        tipDTO.setInformation("Rinse food containers before recycling them.");
        tip = new Tip(tipDTO);
        tip.setId(1L);
    }

    @Test
    public void testSaveTip() {
        when(tipRepository.save(any(Tip.class))).thenReturn(tip);

        Tip savedTip = tipService.saveTip(tipDTO);

        verify(tipRepository, times(1)).save(any(Tip.class));
        assertEquals("Rinse Containers", savedTip.getTitle());
        assertEquals("Rinse food containers before recycling them.", savedTip.getInformation());
    }

    @Test
    public void testGetTipById() {
        when(tipRepository.findById(1L)).thenReturn(Optional.of(tip));

        Optional<Tip> retrievedTip = tipService.getTipById(1L);

        assertTrue(retrievedTip.isPresent());
        assertEquals("Rinse Containers", retrievedTip.get().getTitle());
    }

    @Test
    public void testGetTipByIdNotFound() {
        when(tipRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> tipService.getTipById(99L));

        assertEquals("Tip with ID 99 could not be found", ex.getMessage());
    }

    @Test
    public void testGetTips() {
        TipDTO otherDTO = new TipDTO();
        otherDTO.setTitle("Flatten Boxes");
        otherDTO.setInformation("Flatten cardboard boxes to save space.");
        when(tipRepository.findAll()).thenReturn(List.of(tip, new Tip(otherDTO)));

        List<Tip> tips = tipService.getTips();

        assertEquals(2, tips.size());
        assertEquals("Rinse Containers", tips.get(0).getTitle());
        assertEquals("Flatten Boxes", tips.get(1).getTitle());
    }

    @Test
    public void testUpdateTip() {
        TipDTO updateDTO = new TipDTO();
        updateDTO.setTitle("Rinse All Containers");
        updateDTO.setInformation("Rinse every container before recycling.");
        when(tipRepository.findById(1L)).thenReturn(Optional.of(tip));
        when(tipRepository.save(any(Tip.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tip updatedTip = tipService.updateTip(1L, updateDTO);

        verify(tipRepository, times(1)).save(tip);
        assertEquals("Rinse All Containers", updatedTip.getTitle());
        assertEquals("Rinse every container before recycling.", updatedTip.getInformation());
    }

    @Test
    public void testUpdateTipWithNullTitleKeepsExistingTitle() {
        TipDTO updateDTO = new TipDTO();  // title left null
        updateDTO.setInformation("Rinse every container before recycling.");
        when(tipRepository.findById(1L)).thenReturn(Optional.of(tip));
        when(tipRepository.save(any(Tip.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tip updatedTip = tipService.updateTip(1L, updateDTO);

        assertEquals("Rinse Containers", updatedTip.getTitle());
        assertEquals("Rinse every container before recycling.", updatedTip.getInformation());
    }

    @Test
    public void testUpdateTipWithNullInformationKeepsExistingInformation() {
        TipDTO updateDTO = new TipDTO();  // information left null
        updateDTO.setTitle("Rinse All Containers");
        when(tipRepository.findById(1L)).thenReturn(Optional.of(tip));
        when(tipRepository.save(any(Tip.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tip updatedTip = tipService.updateTip(1L, updateDTO);

        assertEquals("Rinse All Containers", updatedTip.getTitle());
        assertEquals("Rinse food containers before recycling them.", updatedTip.getInformation());
    }

    @Test
    public void testUpdateTipNotFound() {
        when(tipRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> tipService.updateTip(99L, tipDTO));

        assertEquals("Tip not found for update", ex.getMessage());
        verify(tipRepository, never()).save(any(Tip.class));
    }

    @Test
    public void testDeleteTip() {
        when(tipRepository.findById(1L)).thenReturn(Optional.of(tip));

        tipService.deleteTip(1L);

        verify(tipRepository, times(1)).delete(tip);
    }

    @Test
    public void testDeleteTipNotFound() {
        when(tipRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> tipService.deleteTip(99L));

        assertEquals("Tip not found for deletion", ex.getMessage());
        verify(tipRepository, never()).delete(any(Tip.class));
    }
}
