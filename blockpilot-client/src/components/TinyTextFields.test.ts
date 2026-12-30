import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import { ref } from 'vue'
import TinyTextFields from './TinyTextFields.vue'
import { capabilitiesKey } from '../capabilities'
import { TEST_CAPABILITIES } from '../testCapabilities'

function mountFields(props: Record<string, unknown> = {}) {
  return mount(TinyTextFields, {
    global: { provide: { [capabilitiesKey as symbol]: ref(TEST_CAPABILITIES) } },
    props: {
      description: '', 'onUpdate:description': (value: string) => wrapper.setProps({ description: value }),
      note: '', 'onUpdate:note': (value: string) => wrapper.setProps({ note: value }),
      ...props,
    },
  })
}
let wrapper: ReturnType<typeof mountFields>

const input = (name: string) => wrapper.find(`input[name="${name}"]`).element as HTMLInputElement

describe('TinyTextFields', () => {
  it('limits the description and note to what the clock takes', () => {
    wrapper = mountFields()

    expect(input('description').maxLength).toBe(118)
    expect(input('note').maxLength).toBe(16)
  })

  it('binds both fields both ways', async () => {
    wrapper = mountFields({ description: 'MOCK Share Price', note: 'Close' })
    expect(input('description').value).toBe('MOCK Share Price')
    expect(input('note').value).toBe('Close')

    await wrapper.find('input[name="note"]').setValue('At close')

    expect(wrapper.emitted('update:note')).toEqual([['At close']])
    expect(wrapper.props('note')).toBe('At close')
  })

  it('turns the note off and says why when a reason is given', () => {
    wrapper = mountFields({ noteDisabledReason: 'No note with small cents: they use the same cell' })

    expect(input('note').disabled).toBe(true)
    expect(input('note').placeholder).toBe('No note with small cents: they use the same cell')
    expect(input('description').disabled).toBe(false)
  })

  it('leaves the note on, with an example, when there is no reason', () => {
    wrapper = mountFields()

    expect(input('note').disabled).toBe(false)
    expect(input('note').placeholder).toBe('Note (optional), small at the bottom right, e.g. Close')
  })

  it('warns, and keeps the form from saving, when the description would be cut off', async () => {
    wrapper = mountFields()
    await wrapper.find('input[name="description"]').setValue(
      'Babbage dreamed and Ada wrote, Turing cracked the code, ENIAC hummed, the chip was born, and Unix paved the road')

    const warning = 'Too long for the clock\'s 7 cells: it would be cut off after "the".'
    expect(wrapper.find('.too-long').text()).toBe(warning)
    expect(input('description').validationMessage).toBe(warning)
    expect(input('description').getAttribute('aria-invalid')).toBe('true')
  })

  it('clears the warning once the description fits', async () => {
    wrapper = mountFields()
    await wrapper.find('input[name="description"]').setValue('word '.repeat(30))
    await wrapper.find('input[name="description"]').setValue('MOCK Share Price')

    expect(wrapper.find('.too-long').exists()).toBe(false)
    expect(input('description').validationMessage).toBe('')
    expect(input('description').getAttribute('aria-invalid')).toBeNull()
  })
})
