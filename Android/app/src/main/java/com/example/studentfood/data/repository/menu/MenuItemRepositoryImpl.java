package com.example.studentfood.data.repository.menu;

import com.example.studentfood.data.remote.datasource.MenuRemoteDataSource;
import com.example.studentfood.domain.model.place.MenuItem;
import com.example.studentfood.domain.repository.menu.MenuItemRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class MenuItemRepositoryImpl implements MenuItemRepository {

    private final MenuRemoteDataSource menuRemoteDataSource;

    @Inject
    public MenuItemRepositoryImpl(MenuRemoteDataSource menuRemoteDataSource) {
        this.menuRemoteDataSource = menuRemoteDataSource;
    }

    // ================= INSERT =================
    @Override
    public Completable insert(MenuItem menuItem) {
        Map<String, Object> req = new HashMap<>();
        req.put("name", menuItem.getItemName() != null ? menuItem.getItemName() : menuItem.getName());
        req.put("description", menuItem.getDescription() != null ? menuItem.getDescription() : "");
        req.put("price", menuItem.getPrice());
        if (menuItem.getOriginalPrice() > 0) {
            req.put("originalPrice", menuItem.getOriginalPrice());
        }
        if (menuItem.getMenuCategoryId() != null && !menuItem.getMenuCategoryId().isEmpty()) {
            req.put("categoryId", menuItem.getMenuCategoryId());
        }
        String resolvedImg = menuItem.getImageUrl();
        if ((resolvedImg == null || resolvedImg.trim().isEmpty()) && menuItem.getImage() != null) {
            resolvedImg = menuItem.getImage().getUrl();
        }
        if (resolvedImg != null && !resolvedImg.trim().isEmpty()) {
            req.put("imageUrl", resolvedImg);
        }
        req.put("isAvailable", menuItem.isAvailable());
        req.put("isSignature", menuItem.isSignature());
        req.put("sortOrder", menuItem.getSortOrder());

        return menuRemoteDataSource.createMenuItem(menuItem.getPlaceId(), req)
                .doOnSuccess(res -> {
                    if (res != null && res.get("itemId") != null) {
                        menuItem.setItemId(String.valueOf(res.get("itemId")));
                    }
                })
                .ignoreElement();
    }

    @Override
    public Completable insertAll(List<MenuItem> menuItems) {
        return Completable.complete();
    }

    // ================= READ =================
    @Override
    public Single<List<MenuItem>> getAll() {
        return Single.just(Collections.emptyList());
    }

    @Override
    public Single<MenuItem> getById(String itemId) {
        return menuRemoteDataSource.getMenuItemDetail(itemId)
                .map(detailMap -> {
                    if (detailMap != null && !detailMap.isEmpty() && detailMap.get("itemId") != null) {
                        long now = System.currentTimeMillis();
                        String catId = detailMap.get("categoryId") != null ? String.valueOf(detailMap.get("categoryId")) : null;
                        String placeId = detailMap.get("placeId") != null ? String.valueOf(detailMap.get("placeId")) : "";
                        return parseItemMap(placeId, catId, detailMap, now);
                    }
                    throw new NoSuchElementException("MenuItem not found: " + itemId);
                });
    }

    @Override
    public Single<List<MenuItem>> getByPlace(String placeId) {
        return menuRemoteDataSource.getRestaurantMenu(placeId, true)
                .map(menuData -> parseBackendMenuData(placeId, menuData));
    }

    @Override
    public Single<List<MenuItem>> getByCategory(String categoryId) {
        return Single.just(Collections.emptyList());
    }

    @Override
    public Single<List<MenuItem>> getBestSeller() {
        return Single.just(Collections.emptyList());
    }

    @Override
    public Single<List<MenuItem>> searchByName(String keyword) {
        return Single.just(Collections.emptyList());
    }

    @Override
    public Single<List<MenuItem>> getActiveAvailableByPlace(String placeId) {
        return menuRemoteDataSource.getRestaurantMenu(placeId, false)
                .map(menuData -> {
                    List<MenuItem> all = parseBackendMenuData(placeId, menuData);
                    List<MenuItem> available = new ArrayList<>();
                    for (MenuItem item : all) {
                        if (item != null && item.isActive() && item.isAvailable()) {
                            available.add(item);
                        }
                    }
                    return available;
                });
    }

    @Override
    public Single<Integer> countByPlace(String placeId) {
        return getByPlace(placeId)
                .map(List::size)
                .onErrorReturnItem(0);
    }

    // ================= UPDATE =================
    @Override
    public Completable update(MenuItem menuItem) {
        Map<String, Object> req = new HashMap<>();
        req.put("name", menuItem.getItemName() != null ? menuItem.getItemName() : menuItem.getName());
        req.put("description", menuItem.getDescription() != null ? menuItem.getDescription() : "");
        req.put("price", menuItem.getPrice());
        if (menuItem.getOriginalPrice() > 0) {
            req.put("originalPrice", menuItem.getOriginalPrice());
        }
        if (menuItem.getMenuCategoryId() != null && !menuItem.getMenuCategoryId().isEmpty()) {
            req.put("categoryId", menuItem.getMenuCategoryId());
        }
        String resolvedImg = menuItem.getImageUrl();
        if ((resolvedImg == null || resolvedImg.trim().isEmpty()) && menuItem.getImage() != null) {
            resolvedImg = menuItem.getImage().getUrl();
        }
        if (resolvedImg != null && !resolvedImg.trim().isEmpty()) {
            req.put("imageUrl", resolvedImg);
        }
        req.put("isAvailable", menuItem.isAvailable());
        req.put("isSignature", menuItem.isSignature());
        req.put("sortOrder", menuItem.getSortOrder());

        return menuRemoteDataSource.updateMenuItem(menuItem.getItemId(), req)
                .ignoreElement();
    }

    @Override
    public Completable updateAvailable(String itemId, boolean available) {
        return menuRemoteDataSource.updateItemAvailability(itemId, available)
                .ignoreElement();
    }

    @Override
    public Completable addSoldCount(String itemId, int count) {
        return Completable.complete();
    }

    // ================= DELETE =================
    @Override
    public Completable deleteById(String itemId) {
        return menuRemoteDataSource.deleteMenuItem(itemId)
                .ignoreElement();
    }

    @Override
    public Completable deleteByPlace(String placeId) {
        return Completable.complete();
    }

    // ================= CONTRIBUTION =================
    @Override
    public Completable contributeMenuItem(String placeId, String categoryName, String dishName, double price, String description, String photoUrl) {
        Map<String, Object> req = new HashMap<>();
        req.put("categoryName", categoryName);
        req.put("dishName", dishName);
        req.put("price", price);
        if (description != null && !description.isEmpty()) {
            req.put("description", description);
        }
        if (photoUrl != null && !photoUrl.isEmpty()) {
            req.put("photoUrl", photoUrl);
        }
        return menuRemoteDataSource.contributeMenuItem(placeId, req)
                .ignoreElement()
                .subscribeOn(io.reactivex.rxjava3.schedulers.Schedulers.io());
    }

    // ================= HELPERS =================
    private List<MenuItem> parseBackendMenuData(String placeId, Map<String, Object> menuData) {
        List<MenuItem> outItems = new ArrayList<>();
        if (menuData == null) return outItems;
        long now = System.currentTimeMillis();
        Object catsObj = menuData.get("categories");
        if (catsObj instanceof List) {
            for (Object cObj : (List<?>) catsObj) {
                if (cObj instanceof Map) {
                    Map<?, ?> catMap = (Map<?, ?>) cObj;
                    String catId = catMap.get("categoryId") != null ? String.valueOf(catMap.get("categoryId")) : null;
                    String catName = catMap.get("name") != null ? String.valueOf(catMap.get("name")) : null;

                    Object itemsObj = catMap.get("items");
                    if (itemsObj instanceof List) {
                        for (Object iObj : (List<?>) itemsObj) {
                            if (iObj instanceof Map) {
                                MenuItem parsed = parseItemMap(placeId, catId, (Map<?, ?>) iObj, now);
                                parsed.setCategoryName(catName);
                                outItems.add(parsed);
                            }
                        }
                    }
                }
            }
        }

        Object uncatObj = menuData.get("uncategorizedItems");
        if (uncatObj instanceof List) {
            for (Object iObj : (List<?>) uncatObj) {
                if (iObj instanceof Map) {
                    outItems.add(parseItemMap(placeId, null, (Map<?, ?>) iObj, now));
                }
            }
        }
        return outItems;
    }

    private MenuItem parseItemMap(String placeId, String catId, Map<?, ?> itemMap, long now) {
        MenuItem item = new MenuItem();
        item.setItemId(itemMap.get("itemId") != null ? String.valueOf(itemMap.get("itemId")) : UUID.randomUUID().toString());
        item.setPlaceId(placeId);
        item.setMenuCategoryId(catId);
        item.setItemName(itemMap.get("name") != null ? String.valueOf(itemMap.get("name")) : "");
        if (itemMap.get("description") != null) {
            item.setDescription(String.valueOf(itemMap.get("description")));
        }
        if (itemMap.get("price") instanceof Number) {
            item.setPrice(((Number) itemMap.get("price")).doubleValue());
        } else if (itemMap.get("price") != null) {
            try {
                item.setPrice(Double.parseDouble(String.valueOf(itemMap.get("price"))));
            } catch (Exception ignored) {}
        }
        if (itemMap.get("originalPrice") instanceof Number) {
            item.setOriginalPrice(((Number) itemMap.get("originalPrice")).doubleValue());
        }
        if (itemMap.get("soldCount") instanceof Number) {
            item.setSoldCount(((Number) itemMap.get("soldCount")).intValue());
        }
        if (itemMap.get("sortOrder") instanceof Number) {
            item.setSortOrder(((Number) itemMap.get("sortOrder")).intValue());
        }
        if (itemMap.get("imageUrl") != null) {
            item.setImageUrl(String.valueOf(itemMap.get("imageUrl")));
        }
        item.setAvailable(itemMap.get("isAvailable") == null || Boolean.TRUE.equals(itemMap.get("isAvailable")));
        item.setSignature(Boolean.TRUE.equals(itemMap.get("isSignature")));
        item.setActive(true);
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        return item;
    }
}
