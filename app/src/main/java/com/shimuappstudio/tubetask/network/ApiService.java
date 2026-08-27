package com.shimuappstudio.tubetask.network;

import com.shimuappstudio.tubetask.models.AuthResponse;
import com.shimuappstudio.tubetask.models.HomeDataResponse;
import com.shimuappstudio.tubetask.models.TaskResponse;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {
    @FormUrlEncoded
    @POST("register.php")
    Call<AuthResponse> register(
            @Field("name") String name,
            @Field("email") String email,
            @Field("mobile") String mobile,
            @Field("refer_code") String referCode,
            @Field("password") String password,
            @Field("device_id") String deviceId,
            @Field("member_id") String memberId,
            @Field("image") String base64Image,
            @Field("location") String location,
            @Field("language") String language
    );

    @FormUrlEncoded
    @POST("login.php")
    Call<AuthResponse> login(
            @Field("email") String email,
            @Field("password") String password,
            @Field("device_id") String deviceId,
            @Field("location") String location,
            @Field("language") String language
    );

    @GET("get_home_data.php")
    Call<HomeDataResponse> getHomeData();

    @FormUrlEncoded
    @POST("get_user_data.php")
    Call<AuthResponse> getUserData(
            @Field("user_id") int userId,
            @Field("device_id") String deviceId
    );

    @FormUrlEncoded
    @POST("get_subscribe_tasks.php")
    Call<TaskResponse> getSubscribeTasks(
            @Field("user_id") int userId,
            @Field("device_id") String deviceId
    );

    @FormUrlEncoded
    @POST("get_view_tasks.php")
    Call<TaskResponse> getViewTasks(
            @Field("user_id") int userId
    );

    @FormUrlEncoded
    @POST("submit_task.php")
    Call<AuthResponse> submitTask(
            @Field("user_id") int userId,
            @Field("device_id") String deviceId,
            @Field("task_id") Integer taskId,
            @Field("view_task_id") Integer viewTaskId,
            @Field("secret_code") String secretCode,
            @Field("screenshot") String base64Image
    );

    @FormUrlEncoded
    @POST("get_task_history.php")
    Call<TaskResponse> getTaskHistory(
            @Field("user_id") int userId
    );

    @FormUrlEncoded
    @POST("update_fcm_token.php")
    Call<AuthResponse> updateFcmToken(
            @Field("user_id") int userId,
            @Field("fcm_token") String token
    );

    @FormUrlEncoded
    @POST("update_online_status.php")
    Call<AuthResponse> updateOnlineStatus(
            @Field("user_id") int userId
    );

    @FormUrlEncoded
    @POST("get_notifications.php")
    Call<com.shimuappstudio.tubetask.models.NotificationResponse> getNotifications(
            @Field("user_id") int userId
    );

    @FormUrlEncoded
    @POST("get_buy_sell_listings.php")
    Call<com.shimuappstudio.tubetask.models.BuySellResponse> getBuySellListings(
            @Field("category") String category,
            @Field("search") String search,
            @Field("sort") String sort
    );

    @FormUrlEncoded
    @POST("post_listing.php")
    Call<com.shimuappstudio.tubetask.models.AuthResponse> postListing(
            @Field("seller_id") int sellerId,
            @Field("title") String title,
            @Field("description") String description,
            @Field("price") double price,
            @Field("category") String category,
            @Field("subscribers") String subscribers,
            @Field("views_count") String viewsCount,
            @Field("videos_count") String videosCount,
            @Field("likes_count") String likesCount,
            @Field("account_age") String accountAge,
            @Field("is_monetized") int isMonetized,
            @Field("screenshots") String screenshotsJson
    );

    @FormUrlEncoded
    @POST("update_listing_status.php")
    Call<com.shimuappstudio.tubetask.models.AuthResponse> updateListingStatus(
            @Field("listing_id") int id,
            @Field("status") String status // 'available', 'sold', 'deleted'
    );

    @FormUrlEncoded
    @POST("place_bid.php")
    Call<com.shimuappstudio.tubetask.models.AuthResponse> placeBid(
            @Field("user_id") int userId,
            @Field("listing_id") int listingId,
            @Field("amount") double amount
    );

    @FormUrlEncoded
    @POST("get_bids.php")
    Call<com.shimuappstudio.tubetask.models.BidResponse> getBids(
            @Field("listing_id") int listingId
    );

    @FormUrlEncoded
    @POST("create_group_chat.php")
    Call<com.shimuappstudio.tubetask.models.AuthResponse> createGroupChat(
            @Field("listing_id") int listingId,
            @Field("seller_id") int sellerId,
            @Field("buyer_id") int buyerId
    );

    @FormUrlEncoded
    @POST("get_messages.php")
    Call<com.shimuappstudio.tubetask.models.MessageResponse> getMessages(
            @Field("user_id") int userId,
            @Field("other_id") int otherId
    );

    @FormUrlEncoded
    @POST("send_message.php")
    Call<com.shimuappstudio.tubetask.models.AuthResponse> sendMessage(
            @Field("sender_id") int senderId,
            @Field("receiver_id") int receiverId,
            @Field("message") String message
    );

    @FormUrlEncoded
    @POST("get_my_listings.php")
    Call<com.shimuappstudio.tubetask.models.BuySellResponse> getMyListings(
            @Field("user_id") int userId
    );

    @FormUrlEncoded
    @POST("get_chat_list.php")
    Call<com.shimuappstudio.tubetask.models.ChatListResponse> getChatList(
            @Field("user_id") int userId
    );

    @FormUrlEncoded
    @POST("google_auth.php")
    Call<AuthResponse> googleAuth(
            @Field("id_token") String idToken,
            @Field("device_id") String deviceId,
            @Field("location") String location,
            @Field("language") String language
    );

    @FormUrlEncoded
    @POST("verify_subscription.php")
    Call<AuthResponse> verifyYoutubeSub(
            @Field("user_id") int userId,
            @Field("device_id") String deviceId,
            @Field("task_id") int taskId
    );

    @FormUrlEncoded
    @POST("youtube_status.php")
    Call<AuthResponse> getYoutubeStatus(
            @Field("user_id") int userId,
            @Field("device_id") String deviceId
    );

    @FormUrlEncoded
    @POST("update_mobile.php")
    Call<AuthResponse> updateMobile(
            @Field("user_id") int userId,
            @Field("mobile") String mobile,
            @Field("device_id") String deviceId
    );
}
