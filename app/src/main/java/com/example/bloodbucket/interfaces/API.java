package com.example.bloodbucket.interfaces;

import com.example.bloodbucket.models.PushNotificationModel;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface API {

    @Headers({
            "authorization:key=AAAAO-53MSs:APA91bGgIh3cNt5xDI_69gKaoURV5utNd8mITFZUm6jyQLCDIDZbATPZMrT1SG4rR6dcz94I3vFXI0jpuWls4tMC38M9JcEmdG0TWrL2xlUVK82KDZZCoa8sYM2v-PgXSFTVUYPrOY9o",
            "content-type:application/json"
    })
    @POST("fcm/send")
    Call<PushNotificationModel> sendNotification(@Body PushNotificationModel pushNotificationModel);
}
