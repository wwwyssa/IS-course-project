package mapper;

import dto.AdditionalServiceData;
import dto.AppointmentData;
import dto.BookingData;
import dto.BookingDocumentData;
import dto.BookingServiceItemData;
import dto.DailyReportData;
import dto.FeedingRecordData;
import dto.MedicalCardData;
import dto.PaymentData;
import dto.PetData;
import dto.PetActivityData;
import dto.PetLocationData;
import dto.PromoCodeData;
import dto.RoomData;
import dto.RoomCategoryData;
import dto.StoredFileData;
import dto.UserData;
import dto.VetProfileData;
import model.AdditionalService;
import model.Appointment;
import model.Booking;
import model.BookingDocument;
import model.BookingServiceItem;
import model.DailyReport;
import model.FeedingRecord;
import model.MedicalCard;
import model.Payment;
import model.Pet;
import model.PetActivity;
import model.PetLocation;
import model.PromoCode;
import model.Room;
import model.RoomCategory;
import model.StoredFile;
import model.User;
import model.VetProfile;

/** Преобразование Entity в плоские DTO без обхода lazy-связей. */
public final class      EntityMapper {
    private EntityMapper() {
    }

    public static AdditionalServiceData toData(AdditionalService entity) {
        if (entity == null) {
            return null;
        }
        AdditionalServiceData data = new AdditionalServiceData();
        data.serviceId = entity.getServiceId();
        data.name = entity.getName();
        data.price = entity.getPrice();
        return data;
    }

    public static AppointmentData toData(Appointment entity) {
        if (entity == null) {
            return null;
        }
        AppointmentData data = new AppointmentData();
        data.appointmentId = entity.getAppointmentId();
        data.petId = entity.getPetId();
        data.staffId = entity.getStaffId();
        data.serviceId = entity.getServiceId();
        data.startsAt = entity.getStartsAt();
        data.endsAt = entity.getEndsAt();
        return data;
    }

    public static BookingData toData(Booking entity) {
        if (entity == null) {
            return null;
        }
        BookingData data = new BookingData();
        data.bookingId = entity.getBookingId();
        data.petId = entity.getPetId();
        data.roomId = entity.getRoomId();
        data.startDate = entity.getStartDate();
        data.endDate = entity.getEndDate();
        data.status = entity.getStatus();
        data.roomPricePerDay = entity.getRoomPricePerDay();
        data.totalAmount = entity.getTotalAmount();
        data.timePay = entity.getTimePay();
        data.discountPercent = entity.getDiscountPercent();
        return data;
    }

    public static BookingDocumentData toData(BookingDocument entity) {
        if (entity == null) {
            return null;
        }
        BookingDocumentData data = new BookingDocumentData();
        data.documentId = entity.getDocumentId();
        data.bookingId = entity.getBookingId();
        data.paymentId = entity.getPaymentId();
        data.documentType = entity.getDocumentType();
        data.documentNumber = entity.getDocumentNumber();
        data.issuedAt = entity.getIssuedAt();
        data.mimeType = entity.getMimeType();
        data.bucket = entity.getBucket();
        data.s3ObjectKey = entity.getS3ObjectKey();
        data.originalName = entity.getOriginalName();
        data.sizeBytes = entity.getSizeBytes();
        data.createdAt = entity.getCreatedAt();
        return data;
    }

    public static BookingServiceItemData toData(BookingServiceItem entity) {
        if (entity == null) {
            return null;
        }
        BookingServiceItemData data = new BookingServiceItemData();
        data.bookingServiceId = entity.getBookingServiceId();
        data.bookingId = entity.getBookingId();
        data.serviceId = entity.getServiceId();
        data.quantity = entity.getQuantity();
        data.unitPrice = entity.getUnitPrice();
        return data;
    }

    public static DailyReportData toData(DailyReport entity) {
        if (entity == null) {
            return null;
        }
        DailyReportData data = new DailyReportData();
        data.reportId = entity.getReportId();
        data.bookingId = entity.getBookingId();
        data.staffId = entity.getStaffId();
        data.actStatus = entity.getActStatus();
        data.reportText = entity.getReportText();
        data.reportDate = entity.getReportDate();
        data.createdAt = entity.getCreatedAt();
        return data;
    }

    public static FeedingRecordData toData(FeedingRecord entity) {
        if (entity == null) {
            return null;
        }
        FeedingRecordData data = new FeedingRecordData();
        data.activityId = entity.getActivityId();
        data.foodDescription = entity.getFoodDescription();
        data.grams = entity.getGrams();
        return data;
    }

    public static MedicalCardData toData(MedicalCard entity) {
        if (entity == null) {
            return null;
        }
        MedicalCardData data = new MedicalCardData();
        data.cardId = entity.getCardId();
        data.petId = entity.getPetId();
        data.allergies = entity.getAllergies();
        data.verStatus = entity.getVerStatus();
        return data;
    }

    public static PaymentData toData(Payment entity) {
        if (entity == null) {
            return null;
        }
        PaymentData data = new PaymentData();
        data.paymentId = entity.getPaymentId();
        data.bookingId = entity.getBookingId();
        data.amount = entity.getAmount();
        data.currency = entity.getCurrency();
        data.status = entity.getStatus();
        data.idemKey = entity.getIdemKey();
        data.providerPaymentId = entity.getProviderPaymentId();
        data.createdAt = entity.getCreatedAt();
        data.paidAt = entity.getPaidAt();
        return data;
    }

    public static PetData toData(Pet entity) {
        if (entity == null) {
            return null;
        }
        PetData data = new PetData();
        data.petId = entity.getPetId();
        data.ownerId = entity.getOwnerId();
        data.name = entity.getName();
        data.species = entity.getSpecies();
        data.breed = entity.getBreed();
        data.gender = entity.getGender();
        data.characteristics = entity.getCharacteristics();
        data.birthday = entity.getBirthday();
        return data;
    }

    public static PetActivityData toData(PetActivity entity) {
        if (entity == null) {
            return null;
        }
        PetActivityData data = new PetActivityData();
        data.activityId = entity.getActivityId();
        data.bookingId = entity.getBookingId();
        data.locationId = entity.getLocationId();
        data.recordedBy = entity.getRecordedBy();
        data.activityType = entity.getActivityType();
        data.occurredAt = entity.getOccurredAt();
        data.notes = entity.getNotes();
        data.createdAt = entity.getCreatedAt();
        return data;
    }

    public static PetLocationData toData(PetLocation entity) {
        if (entity == null) {
            return null;
        }
        PetLocationData data = new PetLocationData();
        data.locationId = entity.getLocationId();
        data.name = entity.getName();
        return data;
    }

    public static PromoCodeData toData(PromoCode entity) {
        if (entity == null) {
            return null;
        }
        PromoCodeData data = new PromoCodeData();
        data.promoId = entity.getPromoId();
        data.code = entity.getCode();
        data.discountPercent = entity.getDiscountPercent();
        data.isActive = entity.getIsActive();
        return data;
    }

    public static RoomData toData(Room entity) {
        if (entity == null) {
            return null;
        }
        RoomData data = new RoomData();
        data.roomId = entity.getRoomId();
        data.categoryId = entity.getCategoryId();
        data.roomNumber = entity.getRoomNumber();
        data.isAvailable = entity.getIsAvailable();
        return data;
    }

    public static RoomCategoryData toData(RoomCategory entity) {
        if (entity == null) {
            return null;
        }
        RoomCategoryData data = new RoomCategoryData();
        data.categoryId = entity.getCategoryId();
        data.name = entity.getName();
        data.pricePerDay = entity.getPricePerDay();
        return data;
    }

    public static StoredFileData toData(StoredFile entity) {
        if (entity == null) {
            return null;
        }
        StoredFileData data = new StoredFileData();
        data.fileId = entity.getFileId();
        data.cardId = entity.getCardId();
        data.reportId = entity.getReportId();
        data.type = entity.getType();
        data.bucket = entity.getBucket();
        data.s3ObjectKey = entity.getS3ObjectKey();
        data.originalName = entity.getOriginalName();
        data.sizeBytes = entity.getSizeBytes();
        data.createdAt = entity.getCreatedAt();
        return data;
    }

    public static UserData toData(User entity) {
        if (entity == null) {
            return null;
        }
        UserData data = new UserData();
        data.userId = entity.getUserId();
        data.fullName = entity.getFullName();
        data.email = entity.getEmail();
        data.phone = entity.getPhone();
        data.role = entity.getRole();
        data.isBanned = entity.getIsBanned();
        data.telegramId = entity.getTelegramId();
        return data;
    }

    public static VetProfileData toData(VetProfile entity) {
        if (entity == null) {
            return null;
        }
        VetProfileData data = new VetProfileData();
        data.userId = entity.getUserId();
        data.specialization = entity.getSpecialization();
        data.experienceYears = entity.getExperienceYears();
        data.biography = entity.getBiography();
        data.rating = entity.getRating();
        data.isActive = entity.getIsActive();
        return data;
    }
}
