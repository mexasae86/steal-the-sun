// Basin (press и mixer) узнает о новом исследовании сразу, а не после рестарта.
// Create 6.0.10 строит список рецептов basin один раз, Researchd 1.2.5 хранит его для каждой команды отдельно
// и не сбрасывает, когда исследование закончено. Здесь список сбрасывается; Create построит его заново (docs/PITFALLS.md).
const $RecipeTrieFinder = Java.loadClass('com.simibubi.create.foundation.recipe.trie.RecipeTrieFinder')

// Через тик: событие приходит до того, как Researchd открывает рецепты
const clearMachineRecipes = server => server.scheduleInTicks(1, () => $RecipeTrieFinder.LISTENER.onResourceManagerReload(null))

ResearchdEvents.researchCompleted(event => clearMachineRecipes(event.server))
// При входе Researchd пересчитывает закрытые рецепты команды
PlayerEvents.loggedIn(event => clearMachineRecipes(event.server))
