package com.madar.os;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.madar.core.Domain;
import com.madar.core.StarterCatalog;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class StarterCatalogDeviceTest {
    @Test public void bundledContentLoadsOffline() throws Exception {
        List<StarterCatalog.Card> cards=StarterCatalog.read(
            InstrumentationRegistry.getInstrumentation().getTargetContext().getAssets().open(StarterCatalog.ASSET));
        for(Domain.Section section:Domain.Section.values())
            assertTrue(StarterCatalog.search(cards,"",section).size()>=StarterCatalog.MIN_PER_SECTION);
        assertFalse(StarterCatalog.search(cards,"hello",Domain.Section.LISAN).isEmpty());
        assertFalse(StarterCatalog.search(cards,"مرحبًا",Domain.Section.LISAN).isEmpty());
    }
}
