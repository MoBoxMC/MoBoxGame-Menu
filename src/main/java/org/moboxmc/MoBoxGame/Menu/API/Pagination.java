package org.moboxmc.MoBoxGame.Menu.API;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 分页切片和标准上一页/下一页按钮 helper。
 */
public final class Pagination {
    private Pagination() {
    }

    public static <T> Page<T> page(List<T> source, int requestedPage, int pageSize) {
        int safeSize = Math.max(1, pageSize);
        int itemCount = source == null ? 0 : source.size();
        int totalPages = Math.max(1, (itemCount + safeSize - 1) / safeSize);
        int pageNumber = Math.max(1, Math.min(requestedPage, totalPages));
        int from = (pageNumber - 1) * safeSize;
        int to = Math.min(itemCount, from + safeSize);
        List<T> items;
        if (itemCount == 0 || from >= itemCount) {
            items = Collections.emptyList();
        } else {
            items = Collections.unmodifiableList(new ArrayList<T>(source.subList(from, to)));
        }
        return new Page<T>(pageNumber, totalPages, itemCount, items);
    }

    public static <T> void render(final MenuContext context, MenuCanvas canvas, List<T> source,
                                  int pageSize, int[] contentSlots, ItemRenderer<T> renderer,
                                  int previousSlot, IconSpec previousIcon,
                                  int nextSlot, IconSpec nextIcon) {
        Page<T> page = page(source, context.getPage(), pageSize);
        context.setPage(page.getNumber(), page.getTotalPages());
        int[] slots = contentSlots == null ? new int[0] : contentSlots;
        for (int i = 0; i < slots.length && i < page.getItems().size(); i++) {
            T item = page.getItems().get(i);
            renderer.render(context, canvas, slots[i], item, (page.getNumber() - 1) * pageSize + i);
        }
        if (previousSlot >= 0 && previousIcon != null) {
            if (page.hasPrevious()) {
                canvas.button(previousSlot, previousIcon, MenuAction.custom(new MenuActionHandler() {
                    @Override
                    public void handle(MenuContext clickedContext, MenuClick click) {
                        clickedContext.setPage(clickedContext.getPage() - 1);
                        clickedContext.refresh();
                    }
                }));
            } else {
                canvas.set(previousSlot, previousIcon);
            }
        }
        if (nextSlot >= 0 && nextIcon != null) {
            if (page.hasNext()) {
                canvas.button(nextSlot, nextIcon, MenuAction.custom(new MenuActionHandler() {
                    @Override
                    public void handle(MenuContext clickedContext, MenuClick click) {
                        clickedContext.setPage(clickedContext.getPage() + 1);
                        clickedContext.refresh();
                    }
                }));
            } else {
                canvas.set(nextSlot, nextIcon);
            }
        }
    }

    public interface ItemRenderer<T> {
        void render(MenuContext context, MenuCanvas canvas, int slot, T item, int absoluteIndex);
    }

    public static final class Page<T> {
        private final int number;
        private final int totalPages;
        private final int totalItems;
        private final List<T> items;

        private Page(int number, int totalPages, int totalItems, List<T> items) {
            this.number = number;
            this.totalPages = totalPages;
            this.totalItems = totalItems;
            this.items = items;
        }

        public int getNumber() {
            return number;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public int getTotalItems() {
            return totalItems;
        }

        public List<T> getItems() {
            return items;
        }

        public boolean isEmpty() {
            return items.isEmpty();
        }

        public boolean hasPrevious() {
            return number > 1;
        }

        public boolean hasNext() {
            return number < totalPages;
        }
    }
}
