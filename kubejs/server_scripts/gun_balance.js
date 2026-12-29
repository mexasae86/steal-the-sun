// Урон и пробитие оружия TaCZ по калибру (#91, docs/COMBAT.md, раздел «Числа баланса»).
// Урон зависит только от калибра: все оружие одного калибра бьет одинаково. Темп стрельбы, магазин и отдачу дает TaCZ.
// damage: урон пули вблизи; у дробовика урон всего выстрела, он делится на число дробин.
// armorIgnore: доля урона, которая не замечает броню (0–1).
// guns: файлы оружия TaCZ без _data на конце. Новое оружие допиши в строку его калибра.
// После изменения нужен рестарт сервера; клиенты получают числа при входе.
const GUN_CALIBERS = {
  // Firearms I
  '22wmr': { damage: 5.5, armorIgnore: 0, guns: ['taurus943'] },
  '9mm': { damage: 10, armorIgnore: 0, guns: ['glock_17', 'm9a4', 'cz75', 'tec_9', 'b93r', 'hk_mp5a5', 'uzi'] },
  '45acp': { damage: 11, armorIgnore: 0, guns: ['m1911', 'p320', 'hk_mk23', 'ump45', 'vector45', 'm1866'] },
  '45_70': { damage: 21, armorIgnore: 0, guns: ['springfield1873'] },
  '12g': { damage: 27, armorIgnore: 0, guns: ['db_short', 'db_long', 'm870', 'm1897', 'm1014'] },
  // Firearms II
  '357mag': { damage: 15, armorIgnore: 0, guns: ['rhino357', 'deagle_golden'] },
  '50ae': { damage: 21, armorIgnore: 0, guns: ['deagle', 'timeless50'] },
  '500mag': { damage: 23, armorIgnore: 0, guns: ['taurus500'] },
  '46x30': { damage: 9, armorIgnore: 0.1, guns: ['hk_mp7a1'] },
  '57x28': { damage: 10.8, armorIgnore: 0.1, guns: ['p90'] },
  '762x39': { damage: 12, armorIgnore: 0, guns: ['ak47'] },
  '30_06': { damage: 18, armorIgnore: 0.15, guns: ['m700', 'lonetrail'] },
  '792x57': { damage: 18, armorIgnore: 0.15, guns: ['kar98'] }
}

// Берем файл оружия из пака TaCZ и меняем в нем только урон, пробитие и множитель в голову
const SILENCERS = ['muzzle_silencer_knight_qd', 'muzzle_silencer_mirage', 'muzzle_silencer_phantom_s1', 'muzzle_silencer_ptilopsis', 'muzzle_silencer_sg', 'muzzle_silencer_socom_rc1', 'muzzle_silencer_ursus', 'muzzle_silencer_vulture', 'muzzle_silencer_wraith']

ServerEvents.generateData('after_mods', event => {
  Object.keys(GUN_CALIBERS).forEach(caliber => {
    const balance = GUN_CALIBERS[caliber]
    balance.guns.forEach(name => {
      const gun = JsonIO.read('tacz/tacz_default_gun/data/tacz/data/guns/' + name + '_data.json')
      if (!gun || gun.ammo != 'tacz:' + caliber) {
        console.error('gun_balance: ' + name + ' is missing or does not use ' + caliber)
        return
      }
      const extra = gun.bullet.extra_damage
      // Падение урона с расстоянием остается в тех же долях, что у TaCZ
      const near = extra.damage_adjust[0].damage
      extra.damage_adjust.forEach(step => {
        step.damage = Math.round(step.damage / near * balance.damage * 100) / 100
      })
      gun.bullet.damage = balance.damage
      extra.armor_ignore = balance.armorIgnore
      extra.head_shot_multiplier = 1 // голову защищает шлем, отдельного множителя нет
      event.json('tacz:data/guns/' + name + '_data', gun)
    })
  })
  // Выстрел слышно на 256 блоков (config/tacz-common.toml) вместо 64. Глушитель вычитает блоки из этого числа,
  // поэтому вычитаем еще 192: с глушителем слышно на те же 39-46 блоков, что и раньше
  SILENCERS.forEach(name => {
    const attachment = JsonIO.read('tacz/tacz_default_gun/data/tacz/data/attachments/' + name + '_data.json')
    attachment.silence.distance_addend -= 192
    event.json('tacz:data/attachments/' + name + '_data', attachment)
  })
})
