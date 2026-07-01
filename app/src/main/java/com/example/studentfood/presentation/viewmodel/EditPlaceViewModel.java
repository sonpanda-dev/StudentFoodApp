package com.example.studentfood.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.studentfood.domain.model.Category;
import com.example.studentfood.domain.model.Image;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.usecase.GetCategoriesUseCase;
import com.example.studentfood.domain.usecase.GetPlaceUseCase;
import com.example.studentfood.domain.usecase.SavePlaceUseCase;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class EditPlaceViewModel extends ViewModel {
    private final GetPlaceUseCase getPlaceUseCase;
    private final SavePlaceUseCase savePlaceUseCase;
    private final GetCategoriesUseCase getCategoriesUseCase;
    private final CompositeDisposable disposables = new CompositeDisposable();

    private final MutableLiveData<Place> placeLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categoriesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    private final MutableLiveData<String> avatarUri = new MutableLiveData<>("");
    private final MutableLiveData<List<String>> bannerUris = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Image>> descriptionImages = new MutableLiveData<>(new ArrayList<>());

    public EditPlaceViewModel(GetPlaceUseCase getPlaceUseCase, 
                            SavePlaceUseCase savePlaceUseCase,
                            GetCategoriesUseCase getCategoriesUseCase) {
        this.getPlaceUseCase = getPlaceUseCase;
        this.savePlaceUseCase = savePlaceUseCase;
        this.getCategoriesUseCase = getCategoriesUseCase;
        loadCategories();
    }

    public void loadPlace(String placeId, boolean isCreateMode) {
        if (isCreateMode) {
            Place newPlace = new Place();
            String id = "RES_" + System.currentTimeMillis();
            newPlace.setPlaceId(id);
            newPlace.setPlaceType(Place.Type.RESTAURANT);
            placeLiveData.setValue(newPlace);
        } else {
            isLoading.setValue(true);
            disposables.add(getPlaceUseCase.execute(placeId)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(place -> {
                        placeLiveData.setValue(place);
                        avatarUri.setValue(place.getImages().stream()
                                .filter(img -> img.getType() == Image.ImageType.AVATAR)
                                .map(Image::getImageValue)
                                .findFirst().orElse(""));
                        
                        List<String> banners = new ArrayList<>();
                        for (Image img : place.getImages()) {
                            if (img.getType() == Image.ImageType.BANNER) {
                                banners.add(img.getImageValue());
                            }
                        }
                        bannerUris.setValue(banners);

                        List<Image> descImages = new ArrayList<>();
                        for (Image img : place.getImages()) {
                            if (img.getType() == Image.ImageType.DESCRIPTION || img.getType() == Image.ImageType.VIDEO) {
                                descImages.add(img);
                            }
                        }
                        descriptionImages.setValue(descImages);
                        
                        isLoading.setValue(false);
                    }, throwable -> {
                        error.setValue("Failed to load place: " + throwable.getMessage());
                        isLoading.setValue(false);
                    }));
        }
    }

    private void loadCategories() {
        disposables.add(getCategoriesUseCase.execute()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(categoriesLiveData::setValue, throwable -> {
                    error.setValue("Failed to load categories: " + throwable.getMessage());
                }));
    }

    public void savePlace(String name, String description, String phone, String email, 
                         String website, String address, Category selectedCategory,
                         long openTime, long closeTime) {
        Place place = placeLiveData.getValue();
        if (place == null) return;

        if (name == null || name.trim().isEmpty()) {
            error.setValue("Tên quán không được để trống");
            return;
        }

        place.setPlaceName(name);
        place.setDescription(description);
        place.setPhone(phone);
        place.setEmail(email);
        place.setWebsite(website);
        place.setOpenTimeMillis(openTime);
        place.setCloseTimeMillis(closeTime);
        place.setUpdatedAt(System.currentTimeMillis());

        if (selectedCategory != null) {
            place.setCuisine(selectedCategory.getCategoryName());
        }

        if (place.getLocation() == null) {
            com.example.studentfood.domain.model.Location loc = new com.example.studentfood.domain.model.Location();
            loc.setLocationId("LOC_" + place.getPlaceId());
            place.setLocation(loc);
        }
        place.getLocation().setAddress(address);

        List<Image> finalImages = new ArrayList<>();
        String avatar = avatarUri.getValue();
        if (avatar != null && !avatar.isEmpty()) {
            finalImages.add(createImage(place.getPlaceId(), avatar, Image.ImageType.AVATAR, 0));
        }

        List<String> banners = bannerUris.getValue();
        if (banners != null) {
            for (int i = 0; i < banners.size(); i++) {
                finalImages.add(createImage(place.getPlaceId(), banners.get(i), Image.ImageType.BANNER, i + 1));
            }
        }

        List<Image> descMedia = descriptionImages.getValue();
        if (descMedia != null) {
            for (int i = 0; i < descMedia.size(); i++) {
                Image img = descMedia.get(i);
                finalImages.add(createImage(place.getPlaceId(), img.getImageValue(), img.getType(), i + 2));
            }
        }
        place.setImages(finalImages);

        isLoading.setValue(true);
        disposables.add(savePlaceUseCase.execute(place)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doFinally(() -> isLoading.setValue(false))
                .subscribe(() -> {
                    saveSuccess.setValue(true);
                }, throwable -> {
                    error.setValue("Failed to save: " + throwable.getMessage());
                }));
    }

    private Image createImage(String placeId, String url, Image.ImageType type, int sortOrder) {
        Image image = new Image();
        image.setImageId(placeId + "_" + type.name() + "_" + UUID.randomUUID().toString());
        image.setRefId(placeId);
        image.setRefType(Image.RefType.PLACE);
        image.setImageValue(url);
        image.setSource(url.startsWith("content://") ? Image.ImageSource.LOCAL : Image.ImageSource.URL);
        image.setType(type);
        image.setSortOrder(sortOrder);
        image.setUpdatedAt(System.currentTimeMillis());
        return image;
    }

    public void setAvatarUri(String uri) {
        avatarUri.setValue(uri);
    }

    public void addBanners(List<String> uris) {
        List<String> current = new ArrayList<>(bannerUris.getValue());
        int available = 5 - current.size();
        if (available > 0) {
            current.addAll(uris.subList(0, Math.min(uris.size(), available)));
            bannerUris.setValue(current);
        }
    }

    public void removeBanner(int position) {
        List<String> current = new ArrayList<>(bannerUris.getValue());
        if (position >= 0 && position < current.size()) {
            current.remove(position);
            bannerUris.setValue(current);
        }
    }

    public void addDescriptionMedia(List<android.net.Uri> uris, android.content.ContentResolver resolver) {
        List<Image> current = new ArrayList<>(descriptionImages.getValue());
        int currentImages = (int) current.stream().filter(i -> i.getType() == Image.ImageType.DESCRIPTION).count();
        int currentVideos = (int) current.stream().filter(i -> i.getType() == Image.ImageType.VIDEO).count();

        for (android.net.Uri uri : uris) {
            String mimeType = resolver.getType(uri);
            if (mimeType != null && mimeType.startsWith("video/")) {
                if (currentVideos < 1) {
                    Image video = new Image();
                    video.setImageValue(uri.toString());
                    video.setType(Image.ImageType.VIDEO);
                    current.add(video);
                    currentVideos++;
                }
            } else {
                if (currentImages < 5) {
                    Image image = new Image();
                    image.setImageValue(uri.toString());
                    image.setType(Image.ImageType.DESCRIPTION);
                    current.add(image);
                    currentImages++;
                }
            }
        }
        descriptionImages.setValue(current);
    }

    public void removeDescriptionMedia(int position) {
        List<Image> current = new ArrayList<>(descriptionImages.getValue());
        if (position >= 0 && position < current.size()) {
            current.remove(position);
            descriptionImages.setValue(current);
        }
    }

    public void updateLocation(double lat, double lng, String address) {
        Place place = placeLiveData.getValue();
        if (place != null) {
            if (place.getLocation() == null) {
                com.example.studentfood.domain.model.Location loc = new com.example.studentfood.domain.model.Location();
                loc.setLocationId("LOC_" + place.getPlaceId());
                place.setLocation(loc);
            }
            place.getLocation().setLatitude(lat);
            place.getLocation().setLongitude(lng);
            place.getLocation().setAddress(address);
            placeLiveData.setValue(place);
        }
    }

    public LiveData<Place> getPlaceLiveData() { return placeLiveData; }
    public LiveData<List<Category>> getCategoriesLiveData() { return categoriesLiveData; }
    public LiveData<Boolean> getSaveSuccess() { return saveSuccess; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getAvatarUri() { return avatarUri; }
    public MutableLiveData<List<String>> getBannerUris() { return bannerUris; }
    public LiveData<List<Image>> getDescriptionImages() { return descriptionImages; }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
    }
}
