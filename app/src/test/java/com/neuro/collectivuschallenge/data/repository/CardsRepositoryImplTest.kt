package com.neuro.collectivuschallenge.data.repository

import app.cash.turbine.test
import com.neuro.collectivuschallenge.data.db.dao.CardBriefDao
import com.neuro.collectivuschallenge.data.db.dao.CardDetailDao
import com.neuro.collectivuschallenge.data.db.entity.CardAttackEntity
import com.neuro.collectivuschallenge.data.db.entity.CardBriefEntity
import com.neuro.collectivuschallenge.data.db.entity.CardDetailEntity
import com.neuro.collectivuschallenge.data.db.entity.CardWeaknessEntity
import com.neuro.collectivuschallenge.data.network.api.TcgdexApi
import com.neuro.collectivuschallenge.data.network.dto.TcgdexAttackDto
import com.neuro.collectivuschallenge.data.network.dto.TcgdexCardBriefDto
import com.neuro.collectivuschallenge.data.network.dto.TcgdexCardCountDto
import com.neuro.collectivuschallenge.data.network.dto.TcgdexCardDto
import com.neuro.collectivuschallenge.data.network.dto.TcgdexSetBriefDto
import com.neuro.collectivuschallenge.data.network.dto.TcgdexVariantsDto
import com.neuro.collectivuschallenge.data.network.dto.TcgdexWeaknessDto
import com.neuro.collectivuschallenge.domain.model.Attack
import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.model.Weakness
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class CardsRepositoryImplTest {
    private lateinit var api: TcgdexApi
    private lateinit var cardBriefDao: CardBriefDao
    private lateinit var cardDetailDao: CardDetailDao
    private lateinit var repository: CardsRepositoryImpl

    @Before
    fun setUp() {
        api = mockk()
        cardBriefDao = mockk()
        cardDetailDao = mockk()
        repository = CardsRepositoryImpl(api, cardBriefDao, cardDetailDao)
    }

    @Test
    fun `observeCards delegates to dao with provided query and maps entities to domain`() =
        runTest {
            val query = "Pika"
            val entities =
                listOf(
                    cardBriefEntity(
                        id = "xy1-1",
                        localId = "1",
                        name = "Pikachu",
                        image = "https://img/pikachu.png",
                    ),
                    cardBriefEntity(
                        id = "xy1-2",
                        localId = "2",
                        name = "Raichu",
                        image = null,
                    ),
                )

            every { cardBriefDao.observeCards(query) } returns flowOf(entities)

            repository.observeCards(query).test {
                assertEquals(
                    listOf(
                        cardBriefDomain(
                            id = "xy1-1",
                            localId = "1",
                            name = "Pikachu",
                            imageUrl = "https://img/pikachu.png",
                        ),
                        cardBriefDomain(
                            id = "xy1-2",
                            localId = "2",
                            name = "Raichu",
                            imageUrl = null,
                        ),
                    ),
                    awaitItem(),
                )
                awaitComplete()
            }

            verify(exactly = 1) { cardBriefDao.observeCards(query) }
            confirmVerified(cardBriefDao, cardDetailDao, api)
        }

    @Test
    fun `observeCards passes null query to dao when no filter is provided`() =
        runTest {
            val entities = listOf(cardBriefEntity())

            every { cardBriefDao.observeCards(null) } returns flowOf(entities)

            repository.observeCards().test {
                assertEquals(
                    listOf(cardBriefDomain()),
                    awaitItem(),
                )
                awaitComplete()
            }

            verify(exactly = 1) { cardBriefDao.observeCards(null) }
            confirmVerified(cardBriefDao, cardDetailDao, api)
        }

    @Test
    fun `observeCards returns empty list when dao emits empty list`() =
        runTest {
            every { cardBriefDao.observeCards(null) } returns flowOf(emptyList())

            repository.observeCards().test {
                assertEquals(
                    emptyList<CardBrief>(),
                    awaitItem(),
                )
                awaitComplete()
            }

            verify(exactly = 1) { cardBriefDao.observeCards(null) }
            confirmVerified(cardBriefDao, cardDetailDao, api)
        }

    @Test
    fun `refreshCards fetches cards from api with null pagination and stores mapped entities in dao`() =
        runTest {
            val remoteCards =
                listOf(
                    cardBriefDto(
                        id = "xy1-1",
                        localId = "1",
                        name = "Pikachu",
                        image = "https://img/pikachu.png",
                    ),
                    cardBriefDto(
                        id = "xy1-2",
                        localId = "2",
                        name = "Raichu",
                        image = null,
                    ),
                )

            coEvery {
                api.getCards(
                    name = null,
                    page = null,
                    itemsPerPage = null,
                )
            } returns remoteCards

            coEvery { cardBriefDao.replaceAll(any()) } returns Unit

            repository.refreshCards()

            coVerify(exactly = 1) {
                api.getCards(
                    name = null,
                    page = null,
                    itemsPerPage = null,
                )
            }

            coVerify(exactly = 1) {
                cardBriefDao.replaceAll(
                    listOf(
                        cardBriefEntity(
                            id = "xy1-1",
                            localId = "1",
                            name = "Pikachu",
                            image = "https://img/pikachu.png",
                        ),
                        cardBriefEntity(
                            id = "xy1-2",
                            localId = "2",
                            name = "Raichu",
                            image = null,
                        ),
                    ),
                )
            }

            confirmVerified(api, cardBriefDao, cardDetailDao)
        }

    @Test(expected = IllegalStateException::class)
    fun `refreshCards propagates api exception`() =
        runTest {
            coEvery {
                api.getCards(
                    name = null,
                    page = null,
                    itemsPerPage = null,
                )
            } throws IllegalStateException("network failed")

            repository.refreshCards()
        }

    @Test(expected = IllegalStateException::class)
    fun `refreshCards propagates dao exception`() =
        runTest {
            val remoteCards = listOf(cardBriefDto())

            coEvery {
                api.getCards(
                    name = null,
                    page = null,
                    itemsPerPage = null,
                )
            } returns remoteCards

            coEvery { cardBriefDao.replaceAll(any()) } throws IllegalStateException("db failed")

            repository.refreshCards()
        }

    @Test
    fun `observeCardDetail delegates to dao with id and maps entity to domain`() =
        runTest {
            val id = "swsh3-136"
            val entity =
                cardDetailEntity(
                    id = id,
                    localId = "136",
                    name = "Charizard",
                    image = "https://img/charizard.png",
                    category = "Pokemon",
                    rarity = "Rare Holo",
                    illustrator = "Mitsuhiro Arita",
                    setName = "Darkness Ablaze",
                    setId = "swsh3",
                    hp = 170,
                    types = listOf("Fire"),
                    evolveFrom = "Charmeleon",
                    description = "Spits fire.",
                    stage = "Stage2",
                    retreat = 3,
                    regulationMark = "D",
                    attacks =
                        listOf(
                            CardAttackEntity(
                                name = "Claw Slash",
                                effect = "A strong slash.",
                                damage = 80,
                                cost = listOf("Fire", "Colorless"),
                            ),
                        ),
                    weaknesses =
                        listOf(
                            CardWeaknessEntity(
                                type = "Water",
                                value = "×2",
                            ),
                        ),
                    updatedEpochMillis = 1_700_000_000_000L,
                )

            every { cardDetailDao.observeCardDetail(id) } returns flowOf(entity)

            repository.observeCardDetail(id).test {
                assertEquals(
                    com.neuro.collectivuschallenge.domain.model.CardDetail(
                        id = id,
                        localId = "136",
                        name = "Charizard",
                        imageUrl = "https://img/charizard.png",
                        category = "Pokemon",
                        rarity = "Rare Holo",
                        illustrator = "Mitsuhiro Arita",
                        setName = "Darkness Ablaze",
                        setId = "swsh3",
                        hp = 170,
                        types = listOf("Fire"),
                        evolveFrom = "Charmeleon",
                        description = "Spits fire.",
                        stage = "Stage2",
                        retreat = 3,
                        regulationMark = "D",
                        attacks =
                            listOf(
                                Attack(
                                    name = "Claw Slash",
                                    effect = "A strong slash.",
                                    damage = 80,
                                    cost = listOf("Fire", "Colorless"),
                                ),
                            ),
                        weaknesses =
                            listOf(
                                Weakness(
                                    type = "Water",
                                    value = "×2",
                                ),
                            ),
                        updated =
                            ZonedDateTime.ofInstant(
                                Instant.ofEpochMilli(entity.updatedEpochMillis),
                                ZoneOffset.UTC,
                            ),
                    ),
                    awaitItem(),
                )
                awaitComplete()
            }

            verify(exactly = 1) { cardDetailDao.observeCardDetail(id) }
            confirmVerified(api, cardBriefDao, cardDetailDao)
        }

    @Test
    fun `observeCardDetail returns null when dao emits null`() =
        runTest {
            val id = "missing-id"

            every { cardDetailDao.observeCardDetail(id) } returns flowOf(null)

            repository.observeCardDetail(id).test {
                assertEquals(null, awaitItem())
                awaitComplete()
            }

            verify(exactly = 1) { cardDetailDao.observeCardDetail(id) }
            confirmVerified(api, cardBriefDao, cardDetailDao)
        }

    @Test
    fun `refreshCardDetail fetches detail from api and stores mapped entity in dao`() =
        runTest {
            val id = "swsh3-136"
            val remoteCard =
                cardDetailDto(
                    id = id,
                    localId = "136",
                    name = "Charizard",
                    image = "https://img/charizard.png",
                    category = "Pokemon",
                    rarity = "Rare Holo",
                    illustrator = "Mitsuhiro Arita",
                    setName = "Darkness Ablaze",
                    setId = "swsh3",
                    hp = 170,
                    types = listOf("Fire"),
                    evolveFrom = "Charmeleon",
                    description = "Spits fire.",
                    stage = "Stage2",
                    retreat = 3,
                    regulationMark = "D",
                    attacks =
                        listOf(
                            TcgdexAttackDto(
                                cost = listOf("Fire", "Colorless"),
                                name = "Claw Slash",
                                effect = "A strong slash.",
                                damage = 80,
                            ),
                        ),
                    weaknesses =
                        listOf(
                            TcgdexWeaknessDto(
                                type = "Water",
                                value = "×2",
                            ),
                        ),
                    updated = "2024-01-02T03:04:05Z",
                )

            coEvery { api.getCardById(id) } returns remoteCard
            coEvery { cardDetailDao.insert(any()) } returns Unit

            repository.refreshCardDetail(id)

            coVerify(exactly = 1) { api.getCardById(id) }

            coVerify(exactly = 1) {
                cardDetailDao.insert(
                    cardDetailEntity(
                        id = id,
                        localId = "136",
                        name = "Charizard",
                        image = "https://img/charizard.png",
                        category = "Pokemon",
                        rarity = "Rare Holo",
                        illustrator = "Mitsuhiro Arita",
                        setName = "Darkness Ablaze",
                        setId = "swsh3",
                        hp = 170,
                        types = listOf("Fire"),
                        evolveFrom = "Charmeleon",
                        description = "Spits fire.",
                        stage = "Stage2",
                        retreat = 3,
                        regulationMark = "D",
                        attacks =
                            listOf(
                                CardAttackEntity(
                                    name = "Claw Slash",
                                    effect = "A strong slash.",
                                    damage = 80,
                                    cost = listOf("Fire", "Colorless"),
                                ),
                            ),
                        weaknesses =
                            listOf(
                                CardWeaknessEntity(
                                    type = "Water",
                                    value = "×2",
                                ),
                            ),
                        updatedEpochMillis = 1_704_164_645_000L,
                    ),
                )
            }

            confirmVerified(api, cardBriefDao, cardDetailDao)
        }

    @Test(expected = IllegalStateException::class)
    fun `refreshCardDetail propagates api exception`() =
        runTest {
            val id = "swsh3-136"

            coEvery { api.getCardById(id) } throws IllegalStateException("network failed")

            repository.refreshCardDetail(id)
        }

    @Test(expected = IllegalStateException::class)
    fun `refreshCardDetail propagates dao exception`() =
        runTest {
            val id = "swsh3-136"
            val remoteCard = cardDetailDto(id = id)

            coEvery { api.getCardById(id) } returns remoteCard
            coEvery { cardDetailDao.insert(any()) } throws IllegalStateException("db failed")

            repository.refreshCardDetail(id)
        }

    private fun cardBriefDomain(
        id: String = "xy1-1",
        localId: String = "1",
        name: String = "Pikachu",
        imageUrl: String? = "https://img/pikachu.png",
    ) = CardBrief(
        id = id,
        localId = localId,
        name = name,
        imageUrl = imageUrl,
    )

    private fun cardBriefEntity(
        id: String = "xy1-1",
        localId: String = "1",
        name: String = "Pikachu",
        image: String? = "https://img/pikachu.png",
    ) = CardBriefEntity(
        id = id,
        localId = localId,
        name = name,
        image = image,
    )

    private fun cardBriefDto(
        id: String = "xy1-1",
        localId: String = "1",
        name: String = "Pikachu",
        image: String? = "https://img/pikachu.png",
    ) = TcgdexCardBriefDto(
        id = id,
        localId = localId,
        name = name,
        image = image,
    )

    private fun cardDetailEntity(
        id: String = "swsh3-136",
        localId: String = "136",
        name: String = "Charizard",
        image: String? = "https://img/charizard.png",
        category: String = "Pokemon",
        rarity: String? = "Rare Holo",
        illustrator: String? = "Mitsuhiro Arita",
        setName: String = "Darkness Ablaze",
        setId: String = "swsh3",
        hp: Int? = 170,
        types: List<String> = listOf("Fire"),
        evolveFrom: String? = "Charmeleon",
        description: String? = "Spits fire.",
        stage: String? = "Stage2",
        retreat: Int? = 3,
        regulationMark: String? = "D",
        attacks: List<CardAttackEntity> =
            listOf(
                CardAttackEntity(
                    name = "Claw Slash",
                    effect = "A strong slash.",
                    damage = 80,
                    cost = listOf("Fire", "Colorless"),
                ),
            ),
        weaknesses: List<CardWeaknessEntity> =
            listOf(
                CardWeaknessEntity(
                    type = "Water",
                    value = "×2",
                ),
            ),
        updatedEpochMillis: Long = 1_704_164_645_000L,
    ) = CardDetailEntity(
        id = id,
        localId = localId,
        name = name,
        image = image,
        category = category,
        rarity = rarity,
        illustrator = illustrator,
        setName = setName,
        setId = setId,
        hp = hp,
        types = types,
        evolveFrom = evolveFrom,
        description = description,
        stage = stage,
        retreat = retreat,
        regulationMark = regulationMark,
        attacks = attacks,
        weaknesses = weaknesses,
        updatedEpochMillis = updatedEpochMillis,
    )

    private fun cardDetailDto(
        id: String = "swsh3-136",
        localId: String = "136",
        name: String = "Charizard",
        image: String? = "https://img/charizard.png",
        category: String = "Pokemon",
        rarity: String? = "Rare Holo",
        illustrator: String? = "Mitsuhiro Arita",
        setName: String = "Darkness Ablaze",
        setId: String = "swsh3",
        hp: Int? = 170,
        types: List<String>? = listOf("Fire"),
        evolveFrom: String? = "Charmeleon",
        description: String? = "Spits fire.",
        stage: String? = "Stage2",
        retreat: Int? = 3,
        regulationMark: String? = "D",
        attacks: List<TcgdexAttackDto>? =
            listOf(
                TcgdexAttackDto(
                    cost = listOf("Fire", "Colorless"),
                    name = "Claw Slash",
                    effect = "A strong slash.",
                    damage = 80,
                ),
            ),
        weaknesses: List<TcgdexWeaknessDto>? =
            listOf(
                TcgdexWeaknessDto(
                    type = "Water",
                    value = "×2",
                ),
            ),
        updated: String = "2024-01-02T03:04:05Z",
    ) = TcgdexCardDto(
        id = id,
        localId = localId,
        name = name,
        image = image,
        category = category,
        illustrator = illustrator,
        rarity = rarity,
        set =
            TcgdexSetBriefDto(
                id = setId,
                name = setName,
                cardCount = TcgdexCardCountDto(),
            ),
        variants = TcgdexVariantsDto(),
        boosters = null,
        pricing = null,
        updated = updated,
        dexId = null,
        hp = hp,
        types = types,
        evolveFrom = evolveFrom,
        description = description,
        level = null,
        stage = stage,
        suffix = null,
        item = null,
        attacks = attacks,
        weaknesses = weaknesses,
        resistances = null,
        retreat = retreat,
        regulationMark = regulationMark,
        legal = null,
        effect = null,
        trainerType = null,
        energyType = null,
    )
}
