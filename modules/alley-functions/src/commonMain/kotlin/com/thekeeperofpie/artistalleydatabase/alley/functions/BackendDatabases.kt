package com.thekeeperofpie.artistalleydatabase.alley.functions

import androidx.annotation.VisibleForTesting
import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.db.SqlDriver
import com.thekeeperofpie.artistalleydatabase.alley.backend.data.ArtistCatalogQueueEntry
import com.thekeeperofpie.artistalleydatabase.alley.backend.data.BackendColumnAdapters
import com.thekeeperofpie.artistalleydatabase.alley.data.ColumnAdapters
import com.thekeeperofpie.artistalleydatabase.alley.form.data.ArtistFormEntry
import com.thekeeperofpie.artistalleydatabase.alley.form.data.ArtistFormEntryHistory
import com.thekeeperofpie.artistalleydatabase.alley.form.data.ArtistFormNonce
import com.thekeeperofpie.artistalleydatabase.alley.form.data.ArtistFormPublicKey
import com.thekeeperofpie.artistalleydatabase.alley.form.data.StampRallyFormEntry
import com.thekeeperofpie.artistalleydatabase.alley.form.data.StampRallyFormEntryHistory
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.AuthToken
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.RefreshToken
import com.thekeeperofpie.artistalleydatabase.alley.functions.auth.user.UserId
import com.thekeeperofpie.artistalleydatabase.alley.functions.form.AlleyFormDatabase
import com.thekeeperofpie.artistalleydatabase.alley.functions.user.AlleyUserDatabase
import com.thekeeperofpie.artistalleydatabase.alley.user.AuthCode
import com.thekeeperofpie.artistalleydatabase.alley.user.User
import com.thekeeperofpie.artistalleydatabase.alley.user.UserArtist
import com.thekeeperofpie.artistalleydatabase.alley.user.UserArtistNotes
import com.thekeeperofpie.artistalleydatabase.alley.user.UserMerch
import com.thekeeperofpie.artistalleydatabase.alley.user.UserRefreshToken
import com.thekeeperofpie.artistalleydatabase.alley.user.UserSeries
import com.thekeeperofpie.artistalleydatabase.alley.user.UserSession
import com.thekeeperofpie.artistalleydatabase.alley.user.UserStampRally
import com.thekeeperofpie.artistalleydatabase.alley.user.UserStampRallyNotes
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.EncryptedArtistId
import com.thekeeperofpie.artistalleydatabase.shared.alley.data.EncryptedStampRallyId

object BackendDatabases {

    private val userIdAdapter = object : ColumnAdapter<UserId, String> {
        override fun decode(databaseValue: String) = UserId(databaseValue)
        override fun encode(value: UserId) = value.obfuscatedId
    }

    private val refreshTokenAdapter = object : ColumnAdapter<RefreshToken, String> {
        override fun decode(databaseValue: String) = RefreshToken(databaseValue)
        override fun encode(value: RefreshToken) = value.token
    }

    internal fun editDatabase(driver: SqlDriver) = AlleySqlDatabase(
        driver = driver,
        artistCatalogQueueEntryAdapter = ArtistCatalogQueueEntry.Adapter(
            dataYearAdapter = ColumnAdapters.dataYearAdapter,
            artistIdAdapter = ColumnAdapters.uuidAdapter,
        ),
        artistEntryAdapter = ColumnAdapters.artistEntryAdapter,
        artistHistoryEntryAdapter = BackendColumnAdapters.artistHistoryEntryAdapter,
        artistRemoteDataAdapter = BackendColumnAdapters.artistRemoteDataAdapter,
        artistRemoteDataHistoryAdapter = BackendColumnAdapters.artistRemoteDataHistoryAdapter,
        merchEntryAdapter = ColumnAdapters.merchEntryAdapter,
        seriesEntryAdapter = ColumnAdapters.seriesEntryAdapter,
        stampRallyEntryAdapter = ColumnAdapters.stampRallyEntryAdapter,
        stampRallyHistoryEntryAdapter = BackendColumnAdapters.stampRallyHistoryEntryAdapter,
        stampRallyQueueEntryAdapter = BackendColumnAdapters.stampRallyQueueEntryAdapter,
    )

    internal fun formDatabase(driver: SqlDriver) = AlleyFormDatabase(
        driver = driver,
        artistFormEntryAdapter = ArtistFormEntry.Adapter(
            artistIdAdapter = ColumnAdapters.uuidAdapter,
            dataYearAdapter = ColumnAdapters.dataYearAdapter,
            beforeSocialLinksAdapter = ColumnAdapters.listStringAdapter,
            beforeStoreLinksAdapter = ColumnAdapters.listStringAdapter,
            beforePortfolioLinksAdapter = ColumnAdapters.listStringAdapter,
            beforeCatalogLinksAdapter = ColumnAdapters.listStringAdapter,
            beforeCommissionsAdapter = ColumnAdapters.listStringAdapter,
            beforeSeriesInferredAdapter = ColumnAdapters.listStringAdapter,
            beforeSeriesInferredIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            beforeSeriesConfirmedAdapter = ColumnAdapters.listStringAdapter,
            beforeSeriesConfirmedIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            beforeMerchInferredAdapter = ColumnAdapters.listStringAdapter,
            beforeMerchInferredIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            beforeMerchConfirmedAdapter = ColumnAdapters.listStringAdapter,
            beforeMerchConfirmedIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            beforeImagesAdapter = ColumnAdapters.listDatabaseImageAdapter,
            beforeProfileImageAdapter = ColumnAdapters.databaseImageAdapter,
            afterSocialLinksAdapter = ColumnAdapters.listStringAdapter,
            afterStoreLinksAdapter = ColumnAdapters.listStringAdapter,
            afterPortfolioLinksAdapter = ColumnAdapters.listStringAdapter,
            afterCatalogLinksAdapter = ColumnAdapters.listStringAdapter,
            afterCommissionsAdapter = ColumnAdapters.listStringAdapter,
            afterSeriesInferredAdapter = ColumnAdapters.listStringAdapter,
            afterSeriesInferredIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            afterSeriesConfirmedAdapter = ColumnAdapters.listStringAdapter,
            afterSeriesConfirmedIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            afterMerchInferredAdapter = ColumnAdapters.listStringAdapter,
            afterMerchInferredIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            afterMerchConfirmedAdapter = ColumnAdapters.listStringAdapter,
            afterMerchConfirmedIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            afterImagesAdapter = ColumnAdapters.listDatabaseImageAdapter,
            afterProfileImageAdapter = ColumnAdapters.databaseImageAdapter,
            timestampAdapter = ColumnAdapters.instantAdapter,
        ),
        artistFormEntryHistoryAdapter = ArtistFormEntryHistory.Adapter(
            artistIdAdapter = ColumnAdapters.uuidAdapter,
            dataYearAdapter = ColumnAdapters.dataYearAdapter,
            beforeSocialLinksAdapter = ColumnAdapters.listStringAdapter,
            beforeStoreLinksAdapter = ColumnAdapters.listStringAdapter,
            beforePortfolioLinksAdapter = ColumnAdapters.listStringAdapter,
            beforeCatalogLinksAdapter = ColumnAdapters.listStringAdapter,
            beforeCommissionsAdapter = ColumnAdapters.listStringAdapter,
            beforeSeriesInferredAdapter = ColumnAdapters.listStringAdapter,
            beforeSeriesInferredIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            beforeSeriesConfirmedAdapter = ColumnAdapters.listStringAdapter,
            beforeSeriesConfirmedIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            beforeMerchInferredAdapter = ColumnAdapters.listStringAdapter,
            beforeMerchInferredIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            beforeMerchConfirmedAdapter = ColumnAdapters.listStringAdapter,
            beforeMerchConfirmedIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            beforeImagesAdapter = ColumnAdapters.listDatabaseImageAdapter,
            beforeProfileImageAdapter = ColumnAdapters.databaseImageAdapter,
            afterSocialLinksAdapter = ColumnAdapters.listStringAdapter,
            afterStoreLinksAdapter = ColumnAdapters.listStringAdapter,
            afterPortfolioLinksAdapter = ColumnAdapters.listStringAdapter,
            afterCatalogLinksAdapter = ColumnAdapters.listStringAdapter,
            afterCommissionsAdapter = ColumnAdapters.listStringAdapter,
            afterSeriesInferredAdapter = ColumnAdapters.listStringAdapter,
            afterSeriesInferredIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            afterSeriesConfirmedAdapter = ColumnAdapters.listStringAdapter,
            afterSeriesConfirmedIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            afterMerchInferredAdapter = ColumnAdapters.listStringAdapter,
            afterMerchInferredIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            afterMerchConfirmedAdapter = ColumnAdapters.listStringAdapter,
            afterMerchConfirmedIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            afterImagesAdapter = ColumnAdapters.listDatabaseImageAdapter,
            afterProfileImageAdapter = ColumnAdapters.databaseImageAdapter,
            timestampAdapter = ColumnAdapters.instantAdapter,
        ),
        artistFormNonceAdapter = ArtistFormNonce.Adapter(
            artistIdAdapter = ColumnAdapters.uuidAdapter,
            nonceAdapter = ColumnAdapters.uuidAdapter,
            timestampAdapter = ColumnAdapters.instantAdapter,
        ),
        artistFormPublicKeyAdapter = ArtistFormPublicKey.Adapter(
            artistIdAdapter = ColumnAdapters.uuidAdapter,
        ),
        stampRallyFormEntryAdapter = StampRallyFormEntry.Adapter(
            dataYearAdapter = ColumnAdapters.dataYearAdapter,
            artistIdAdapter = ColumnAdapters.uuidAdapter,
            beforeTablesAdapter = ColumnAdapters.listStringAdapter,
            beforeStartTablesAdapter = ColumnAdapters.setStringAdapter,
            beforeEndTablesAdapter = ColumnAdapters.setStringAdapter,
            beforeLinksAdapter = ColumnAdapters.listStringAdapter,
            beforeTableMinAdapter = ColumnAdapters.tableMinAdapter,
            beforePrizeMerchAdapter = ColumnAdapters.listStringAdapter,
            beforePrizeMerchIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            beforeSeriesAdapter = ColumnAdapters.listStringAdapter,
            beforeSeriesIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            beforeMerchAdapter = ColumnAdapters.listStringAdapter,
            beforeMerchIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            beforeImagesAdapter = ColumnAdapters.listDatabaseImageAdapter,
            afterTablesAdapter = ColumnAdapters.listStringAdapter,
            afterLinksAdapter = ColumnAdapters.listStringAdapter,
            afterTableMinAdapter = ColumnAdapters.tableMinAdapter,
            afterStartTablesAdapter = ColumnAdapters.setStringAdapter,
            afterEndTablesAdapter = ColumnAdapters.setStringAdapter,
            afterPrizeMerchAdapter = ColumnAdapters.listStringAdapter,
            afterPrizeMerchIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            afterSeriesAdapter = ColumnAdapters.listStringAdapter,
            afterSeriesIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            afterMerchAdapter = ColumnAdapters.listStringAdapter,
            afterMerchIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            afterImagesAdapter = ColumnAdapters.listDatabaseImageAdapter,
            timestampAdapter = ColumnAdapters.instantAdapter,
        ),
        stampRallyFormEntryHistoryAdapter = StampRallyFormEntryHistory.Adapter(
            dataYearAdapter = ColumnAdapters.dataYearAdapter,
            artistIdAdapter = ColumnAdapters.uuidAdapter,
            beforeTablesAdapter = ColumnAdapters.listStringAdapter,
            beforeStartTablesAdapter = ColumnAdapters.setStringAdapter,
            beforeEndTablesAdapter = ColumnAdapters.setStringAdapter,
            beforeLinksAdapter = ColumnAdapters.listStringAdapter,
            beforeTableMinAdapter = ColumnAdapters.tableMinAdapter,
            beforePrizeMerchAdapter = ColumnAdapters.listStringAdapter,
            beforePrizeMerchIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            beforeSeriesAdapter = ColumnAdapters.listStringAdapter,
            beforeSeriesIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            beforeMerchAdapter = ColumnAdapters.listStringAdapter,
            beforeMerchIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            beforeImagesAdapter = ColumnAdapters.listDatabaseImageAdapter,
            afterTablesAdapter = ColumnAdapters.listStringAdapter,
            afterStartTablesAdapter = ColumnAdapters.setStringAdapter,
            afterEndTablesAdapter = ColumnAdapters.setStringAdapter,
            afterLinksAdapter = ColumnAdapters.listStringAdapter,
            afterTableMinAdapter = ColumnAdapters.tableMinAdapter,
            afterPrizeMerchAdapter = ColumnAdapters.listStringAdapter,
            afterPrizeMerchIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            afterSeriesAdapter = ColumnAdapters.listStringAdapter,
            afterSeriesIdsAdapter = ColumnAdapters.listSeriesIdAdapter,
            afterMerchAdapter = ColumnAdapters.listStringAdapter,
            afterMerchIdsAdapter = ColumnAdapters.listMerchIdAdapter,
            afterImagesAdapter = ColumnAdapters.listDatabaseImageAdapter,
            timestampAdapter = ColumnAdapters.instantAdapter,
        ),
    )

    @VisibleForTesting
    fun userDatabase(driver: SqlDriver) = AlleyUserDatabase(
            driver = driver,
            authCodeAdapter = AuthCode.Adapter(userIdAdapter = userIdAdapter),
            userAdapter = User.Adapter(
                userIdAdapter = userIdAdapter,
                createdAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
            userArtistAdapter = UserArtist.Adapter(
                userIdAdapter = userIdAdapter,
                dataYearAdapter = ColumnAdapters.dataYearAdapter,
                updatedAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
            userArtistNotesAdapter = UserArtistNotes.Adapter(
                userIdAdapter = userIdAdapter,
                dataYearAdapter = ColumnAdapters.dataYearAdapter,
                artistIdAdapter = object : ColumnAdapter<EncryptedArtistId, String> {
                    override fun decode(databaseValue: String) = EncryptedArtistId(databaseValue)
                    override fun encode(value: EncryptedArtistId) = value.id
                },
                updatedAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
            userMerchAdapter = UserMerch.Adapter(
                userIdAdapter = userIdAdapter,
                updatedAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
            userRefreshTokenAdapter = UserRefreshToken.Adapter(
                userIdAdapter = userIdAdapter,
                refreshTokenAdapter = refreshTokenAdapter,
                createdAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
            userSeriesAdapter = UserSeries.Adapter(
                userIdAdapter = userIdAdapter,
                updatedAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
            userSessionAdapter = UserSession.Adapter(
                userIdAdapter = userIdAdapter,
                authTokenAdapter = object : ColumnAdapter<AuthToken, String> {
                    override fun decode(databaseValue: String) = AuthToken(databaseValue)
                    override fun encode(value: AuthToken) = value.token
                },
                refreshTokenAdapter = refreshTokenAdapter,
                createdAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
            userStampRallyAdapter = UserStampRally.Adapter(
                userIdAdapter = userIdAdapter,
                updatedAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
            userStampRallyNotesAdapter = UserStampRallyNotes.Adapter(
                userIdAdapter = userIdAdapter,
                stampRallyIdAdapter = object : ColumnAdapter<EncryptedStampRallyId, String> {
                    override fun decode(databaseValue: String) = EncryptedStampRallyId(databaseValue)
                    override fun encode(value: EncryptedStampRallyId) = value.id
                },
                updatedAtAdapter = ColumnAdapters.instantEpochSecondsAdapter,
            ),
        )
}
