public class ListingNotFoundException extends RuntimeException {
    public ListingNotFoundException(int id) {
        super("Listing id " + id + " Not Found (The File is Deleted)");
    }
}