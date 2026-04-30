# Demo Video Script

Hello, my name is [Your Name], and this is my SIT708 Pass Task 7.1 Lost and Found App demonstration.

First, I will explain the overall user interface. When the app launches, the home screen appears with two clear buttons. The first button is used to create a new advert, and the second button shows all lost and found items saved in the app. This simple structure makes the app easy to use for beginners.

Next, I will open the create advert screen. On this screen, the user chooses whether the item is lost or found using radio buttons. Then the user enters the required details including name, phone number, description, date, and location. There is also a category dropdown with Electronics, Pets, Wallets, Keys, Documents, and Other. The user must upload an image before the advert can be saved. If any field is empty, the app shows a message asking the user to complete the form.

Now I will demonstrate the image upload feature. When I press the upload image button, I can select an image from the device. After selecting the image, a preview appears in the form. This ensures that every advert includes a picture.

When I press Save Advert, the app automatically creates a timestamp showing when the advert was posted. The record is then saved into the local Room database. This means the data remains stored on the device even after the screen changes.

Next, I will open the list screen. Here, all adverts are displayed in a RecyclerView. Each row shows the item name, category, lost or found type, location, posted timestamp, and image. At the top of the screen, there is a category filter. I can choose a category such as Keys or Pets to narrow the results.

If I tap any advert, the details screen opens. This screen shows all saved fields, including the image, contact details, location, category, item date, and timestamp. At the bottom there is a Remove button. This is used when the owner has found the item or the case is closed.

Finally, I will press Remove to delete the advert from the Room database. The app returns to the previous screen, and the deleted item no longer appears in the list.

This demonstrates the complete Lost and Found App, including UI structure, database logic, advert creation, image upload, category filtering, timestamps, and the remove advert function. Thank you.
